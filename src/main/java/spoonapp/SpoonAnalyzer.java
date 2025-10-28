package spoonapp;

import spoon.Launcher;
import spoon.reflect.CtModel;
import spoon.reflect.declaration.CtType;
import spoon.reflect.declaration.CtExecutable;
import spoon.reflect.code.CtInvocation;
import spoon.reflect.visitor.filter.TypeFilter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Classe principale pour l'analyse de code Java avec Spoon.
 * Ce programme analyse un projet Java pour construire un graphe d'appel,
 * calculer le couplage entre les classes, et identifier des modules.
 */
public class SpoonAnalyzer {

    /**
     * Point d'entrée du programme.
     * @param args Les arguments de la ligne de commande (non utilisés).
     */
    public static void main(String[] args) {
        // Chemin vers le projet Java à analyser.
        // Ce chemin doit pointer vers le répertoire racine des sources.
        String projectPath = "sample_project/src/main/java/";
        /* String projectPath = "/Users/karadeniz/eclipse-workspace/TP.POO/src/"; */

        System.out.println("Début de l'analyse du projet : " + projectPath);
        SpoonAnalyzer analyzer = new SpoonAnalyzer();
        analyzer.analyzeProject(projectPath);
        System.out.println("Analyse terminée.");
    }

    /**
     * Orchestre l'ensemble du processus d'analyse.
     * @param projectPath Le chemin vers le projet à analyser.
     */
    public void analyzeProject(String projectPath) {
        // 1. Chargement du modèle Spoon à partir du chemin du projet
        CtModel model = buildSpoonModel(projectPath);
        if (model == null) {
            System.err.println("Erreur : Le modèle Spoon n'a pas pu être construit. Vérifiez le chemin du projet.");
            return;
        }

        // 2. Construction du graphe d'appel
        Map<String, Set<String>> callGraph = buildCallGraph(model);
        printCallGraph(callGraph);

        // 3. Calcul du graphe de couplage
        Map<String, Map<String, Double>> couplingGraph = calculateCouplingGraph(model);
        printCouplingGraph(couplingGraph);

        // 4. Identification des modules
        double cohesionThreshold = 0.05; // Seuil de cohésion pour la détection de modules
        ModuleIdentifier moduleIdentifier = new ModuleIdentifier();
        List<Set<String>> modules = moduleIdentifier.identifyModules(couplingGraph, cohesionThreshold);
        printModules(modules);
    }

    /**
     * Charge le code source d'un projet Java et construit le méta-modèle Spoon.
     * @param path Le chemin vers les fichiers source.
     * @return Le modèle Spoon (CtModel) du projet.
     */
    private CtModel buildSpoonModel(String path) {
        System.out.println("\n--- Étape 1: Chargement du modèle Spoon ---");
        Launcher launcher = new Launcher();
        launcher.addInputResource(path);
        // Construit le modèle sans exécuter l'analyse complète (plus rapide)
        launcher.buildModel();
        System.out.println("Modèle chargé avec succès.");
        return launcher.getModel();
    }

    /**
     * Parcourt le modèle Spoon pour construire un graphe d'appel entre les classes.
     * @param model Le modèle Spoon du projet.
     * @return Une map représentant le graphe d'appel (Classe appelante -> Set de classes appelées).
     */
        private Map<String, Set<String>> buildCallGraph(CtModel model) {
            System.out.println("\n--- Étape 2: Construction du graphe d'appel ---");
            Map<String, Set<String>> callGraph = new HashMap<>();
    
            // On filtre toutes les invocations de méthodes dans le modèle
            for (CtInvocation<?> invocation : model.getElements(new TypeFilter<>(CtInvocation.class))) {
                // Récupère la classe qui effectue l'appel
                CtType<?> callingClass = invocation.getParent(CtType.class);
                // Récupère la déclaration de la méthode appelée
                CtExecutable<?> calledExecutable = invocation.getExecutable().getDeclaration();
    
                if (callingClass != null && calledExecutable != null) {
                    // Récupère la classe contenant la méthode appelée
                    CtType<?> calledClass = calledExecutable.getParent(CtType.class);
    
                    if (calledClass != null) {
                        String callingClassName = callingClass.getQualifiedName();
                        String calledClassName = calledClass.getQualifiedName();
    
                        // On ne considère que les appels inter-classes et on ignore les appels aux libs standard
                        if (!callingClassName.equals(calledClassName) && !calledClassName.startsWith("java.") && !calledClassName.startsWith("javax.")) {
                            // Ajoute l'appel au graphe
                            callGraph.computeIfAbsent(callingClassName, k -> new HashSet<>()).add(calledClassName);
                        }
                    }
                }
            }
            System.out.println("Graphe d'appel construit.");
            return callGraph;
        }
    
        /**
         * Calcule le graphe de couplage pondéré en parcourant le modèle Spoon.
         * @param model Le modèle Spoon du projet.
         * @return Une map représentant le graphe de couplage (Classe A -> (Classe B -> Poids)).
         */
        private Map<String, Map<String, Double>> calculateCouplingGraph(CtModel model) {
            System.out.println("\n--- Étape 3: Calcul du graphe de couplage ---");
            Map<String, Map<String, Double>> couplingGraph = new HashMap<>();
            Map<String, Map<String, Integer>> callCounts = new HashMap<>();
            int totalInvocations = 0;
    
            // On parcourt toutes les invocations pour avoir le décompte exact des appels
            for (CtInvocation<?> invocation : model.getElements(new TypeFilter<>(CtInvocation.class))) {
                CtType<?> callingClass = invocation.getParent(CtType.class);
                CtExecutable<?> calledExecutable = invocation.getExecutable().getDeclaration();
    
                if (callingClass != null && calledExecutable != null) {
                    CtType<?> calledClass = calledExecutable.getParent(CtType.class);
    
                    if (calledClass != null) {
                        String callingClassName = callingClass.getQualifiedName();
                        String calledClassName = calledClass.getQualifiedName();
    
                        // On ne considère que les appels inter-classes et on ignore les appels aux libs standard
                        if (!callingClassName.equals(calledClassName) && !calledClassName.startsWith("java.") && !calledClassName.startsWith("javax.")) {
                            // On incrémente le nombre total d'invocations inter-classes
                            totalInvocations++;
                            // On compte le nombre d'appels de A vers B
                            callCounts.computeIfAbsent(callingClassName, k -> new HashMap<>())
                                      .merge(calledClassName, 1, Integer::sum);
                        }
                    }
                }
            }
    
            // Affichage du nombre total d'appels inter-classes
            System.out.println("Nombre total d'appels inter-classes (hors libs standard) détectés : " + totalInvocations);
    
            if (totalInvocations == 0) {
                System.out.println("Aucune relation inter-classe (hors libs standard) trouvée. Le graphe de couplage est vide.");
                return couplingGraph;
            }
    
            // Calcul des poids de couplage
            // Le poids est (nombre d'appels de A vers B) / (nombre total d'appels inter-classes)
            for (Map.Entry<String, Map<String, Integer>> entry : callCounts.entrySet()) {
                String caller = entry.getKey();
                for (Map.Entry<String, Integer> callEntry : entry.getValue().entrySet()) {
                    String callee = callEntry.getKey();
                    int count = callEntry.getValue();
                    double weight = (double) count / totalInvocations;
    
                    couplingGraph.computeIfAbsent(caller, k -> new HashMap<>()).put(callee, weight);
                }
            }
            System.out.println("Graphe de couplage calculé.");
            return couplingGraph;
        }
        /**
     * Affiche le graphe d'appel dans la console.
     * @param callGraph Le graphe d'appel à afficher.
     */
    private void printCallGraph(Map<String, Set<String>> callGraph) {
        System.out.println("\n--- Affichage du Graphe d'Appel ---");
        if (callGraph.isEmpty()) {
            System.out.println("Le graphe d'appel est vide.");
            return;
        }
        for (Map.Entry<String, Set<String>> entry : callGraph.entrySet()) {
            System.out.println("Classe '" + entry.getKey() + "' appelle :\n");
            for (String called : entry.getValue()) {
                System.out.println("  -> '" + called + "'\n");
            }
        }
    }

    /**
     * Affiche le graphe de couplage pondéré dans la console.
     * @param couplingGraph Le graphe de couplage à afficher.
     */
    private void printCouplingGraph(Map<String, Map<String, Double>> couplingGraph) {
        System.out.println("\n--- Affichage du Graphe de Couplage (avec poids) ---");
        if (couplingGraph.isEmpty()) {
            System.out.println("Le graphe de couplage est vide.");
            return;
        }
        for (Map.Entry<String, Map<String, Double>> entry : couplingGraph.entrySet()) {
            for (Map.Entry<String, Double> coupling : entry.getValue().entrySet()) {
                System.out.printf("Couplage : '%s' -> '%s' | Poids = %.4f%n",
                        entry.getKey(), coupling.getKey(), coupling.getValue());
            }
        }
    }

    /**
     * Affiche les modules identifiés dans la console.
     * @param modules La liste des modules (un module est un ensemble de noms de classes).
     */
    private void printModules(List<Set<String>> modules) {
        System.out.println("\n--- Étape 4: Affichage des Modules Détectés ---");
        if (modules.isEmpty()) {
            System.out.println("Aucun module n'a été détecté.");
            return;
        }
        int moduleNumber = 1;
        for (Set<String> module : modules) {
            System.out.println("Module " + moduleNumber++ + " :\n");
            for (String className : module) {
                System.out.println("  - " + className + "\n");
            }
        }
    }

    /**
     * Classe interne (simulation) pour l'identification de modules.
     * Une implémentation réelle utiliserait des algorithmes de clustering plus complexes.
     * Cette version simplifiée regroupe les classes fortement couplées.
     */
    public static class ModuleIdentifier {

        /**
         * Identifie des modules à partir d'un graphe de couplage et d'un seuil.
         * @param couplingGraph Le graphe de couplage pondéré.
         * @param threshold Le seuil de cohésion.
         * @return Une liste de modules, où chaque module est un ensemble de classes.
         */
        public List<Set<String>> identifyModules(Map<String, Map<String, Double>> couplingGraph, double threshold) {
            List<Set<String>> modules = new ArrayList<>();
            Set<String> allClassNames = getAllClasses(couplingGraph);
            Set<String> visited = new HashSet<>();

            for (String className : allClassNames) {
                if (!visited.contains(className)) {
                    Set<String> newModule = new HashSet<>();
                    // Explore le graphe à partir de la classe actuelle pour former un module
                    discoverModule(className, newModule, visited, couplingGraph, threshold);
                    if (!newModule.isEmpty()) {
                        modules.add(newModule);
                    }
                }
            }
            return modules;
        }

        /**
         * Méthode récursive pour découvrir un module par parcours en profondeur.
         */
        private void discoverModule(String currentClass, Set<String> currentModule, Set<String> visited,
                                    Map<String, Map<String, Double>> graph, double threshold) {
            visited.add(currentClass);
            currentModule.add(currentClass);

            // Cherche les voisins fortement couplés (dans les deux sens)
            Map<String, Double> outgoingCouplings = graph.getOrDefault(currentClass, new HashMap<>());
            for (Map.Entry<String, Double> entry : outgoingCouplings.entrySet()) {
                if (entry.getValue() >= threshold && !visited.contains(entry.getKey())) {
                    discoverModule(entry.getKey(), currentModule, visited, graph, threshold);
                }
            }
            
            // Vérifie aussi les couplages entrants
            for(Map.Entry<String, Map<String, Double>> entry : graph.entrySet()){
                if(entry.getValue().containsKey(currentClass) && entry.getValue().get(currentClass) >= threshold && !visited.contains(entry.getKey())){
                    discoverModule(entry.getKey(), currentModule, visited, graph, threshold);
                }
            }
        }

        /**
         * Récupère l'ensemble de toutes les classes présentes dans le graphe de couplage.
         */
        private Set<String> getAllClasses(Map<String, Map<String, Double>> graph) {
            Set<String> classNames = new HashSet<>();
            for (Map.Entry<String, Map<String, Double>> entry : graph.entrySet()) {
                classNames.add(entry.getKey());
                classNames.addAll(entry.getValue().keySet());
            }
            return classNames;
        }
    }
}

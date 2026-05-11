package decryptGA;
import java.util.Random;

/**
 * Main Genetic Algorithm class.
 * Runs the evolution process to find the best key for decrypting text.
 */
public class GA {
    private int populationSize;
    private int keyLength;
    private double mutationRate;
    private int elitismCount;
    private int maxGeneration;
    private String crossoverType;
    private double crossoverRate;
    private double finalAverageFitness;
    private static Random random = new Random();

    /**
     * Sets a fixed seed for repeatable runs.
     * @param seed random seed value
     */
    public static void setSeed(long seed) {
        random = new Random(seed);
    }

    /**
     * Creates a GA system with basic parameters.
     * @param populationSize number of chromosomes in each generation
     * @param keyLength length of each key
     * @param mutationRate mutation probability
     * @param elitismCount number of best chromosomes to keep each generation
     * @param maxGeneration number of generations to run
     */
    public GA(int populationSize, int keyLength, double mutationRate, int elitismCount, int maxGeneration) {
        this.populationSize = populationSize;
        this.keyLength = keyLength;
        this.mutationRate = mutationRate;
        this.elitismCount = elitismCount;
        this.maxGeneration = maxGeneration;

    }

    /**
     * Sets the type of crossover to use (uniform or onepoint).
     * @param type crossover type name
     */
    public void setCrossoverType(String type) {
        this.crossoverType = type.toLowerCase();
    }

    /**
     * Sets how often crossover happens.
     * @param rate crossover probability (0–1)
     */
    public void setCrossoverRate(double rate) {
        this.crossoverRate = rate;
    }

    /**
     * Selects a chromosome using tournament selection.
     * The best one out of a few random picks wins.
     * @param pop current population
     * @param tournamentSize how many candidates to compare
     * @return selected chromosome
     */
    private Chromosome tournamentSelection(Population pop, int tournamentSize) {
        Chromosome best = null;
        for (int i = 0; i < tournamentSize; i++) {
            Chromosome c = pop.getRandom();
            if (best == null || c.getFitness() < best.getFitness()) {
                best = c;
            }
        }
        return new Chromosome(best);
    }

    /**
     * One-point crossover: splits at a random index and swaps halves.
     * @param parent1 first parent
     * @param parent2 second parent
     * @return new child chromosome
     */
    private Chromosome onePointCrossOver(Chromosome parent1, Chromosome parent2) {
        char[] genes1 = parent1.getGenes();
        char[] genes2 = parent2.getGenes();
        char[] childGenes = new char[keyLength];
        int crossPoint = random.nextInt(keyLength);

        for (int i = 0; i < keyLength; i++) {
            childGenes[i] = (i < crossPoint) ? genes1[i] : genes2[i];
        }

        Chromosome child = new Chromosome(keyLength);
        System.arraycopy(childGenes, 0, child.getGenes(), 0, keyLength);
        return child;
    }

    /**
     * Uniform crossover: randomly chooses genes from either parent.
     * @param parent1 first parent
     * @param parent2 second parent
     * @return new child chromosome
     */
    private Chromosome uniformCrossOver(Chromosome parent1, Chromosome parent2) {
        char[] genes1 = parent1.getGenes();
        char[] genes2 = parent2.getGenes();
        char[] childGenes = new char[keyLength];

        for (int i = 0; i < keyLength; i++) {
            if (random.nextBoolean()) childGenes[i] = genes1[i];
            else childGenes[i] = genes2[i];
        }

        Chromosome child = new Chromosome(keyLength);
        System.arraycopy(childGenes, 0, child.getGenes(), 0, keyLength);
        return child;
    }

    private Chromosome threeParentCrossover(Chromosome p1, Chromosome p2, Chromosome p3) {
        char[] g1 = p1.getGenes();
        char[] g2 = p2.getGenes();
        char[] g3 = p3.getGenes();
        char[] childGenes = new char[keyLength];

        for (int i = 0; i < keyLength; i++) {
            if (g1[i] == g2[i] || g1[i] == g3[i]) {
                childGenes[i] = g1[i];
            } else if (g2[i] == g3[i]) {
                childGenes[i] = g2[i];
            } else {
                // If no agreement, choose randomly
                int r = random.nextInt(3);
                childGenes[i] = (r == 0) ? g1[i] : (r == 1 ? g2[i] : g3[i]);
            }
        }

        Chromosome child = new Chromosome(keyLength);
        System.arraycopy(childGenes, 0, child.getGenes(), 0, keyLength);
        return child;
    }

    public double getFinalAverageFitness() {
        return finalAverageFitness;
    }
    /**
     * Runs the full GA: selection, crossover, mutation, and elitism.
     * Finds the best key by improving solutions each generation.
     * @param ciphertext encrypted text to decrypt
     * @param seed seed for randomness
     * @return global best best chromosome found
     */
    public Chromosome runGA(String ciphertext, long seed) {

        Population pop = new Population(populationSize, keyLength);
        pop.evaluateAll(ciphertext);
        Chromosome globalBest = pop.getBest();

        for (int gen = 1; gen <= maxGeneration; gen++) {

            Population newPop = new Population(populationSize, keyLength);

            for (int i = 0; i < elitismCount; i++) {
                newPop.getChromosomes()[i] = pop.getChromosomes()[i];
            }

            for (int i = elitismCount; i < populationSize; i += 2) {

                Chromosome child1, child2;

                if (Math.random() < crossoverRate) {

                    if (crossoverType.equals("three")) {
                        Chromosome parent1 = tournamentSelection(pop, 3);
                        Chromosome parent2 = tournamentSelection(pop, 3);
                        Chromosome parent3 = tournamentSelection(pop, 3);

                        child1 = threeParentCrossover(parent1, parent2, parent3);

                        child2 = new Chromosome(parent1);

                    } else {
                        Chromosome parent1 = tournamentSelection(pop, 3);
                        Chromosome parent2 = tournamentSelection(pop, 3);

                        if (crossoverType.equals("uniform")) {
                            child1 = uniformCrossOver(parent1, parent2);
                            child2 = uniformCrossOver(parent2, parent1);
                        } else {
                            child1 = onePointCrossOver(parent1, parent2);
                            child2 = onePointCrossOver(parent2, parent1);
                        }
                    }

                } else {
                    Chromosome parent1 = tournamentSelection(pop, 3);
                    Chromosome parent2 = tournamentSelection(pop, 3);
                    child1 = new Chromosome(parent1);
                    child2 = new Chromosome(parent2);
                }

                double adaptiveMutation = mutationRate * (1.0 - (double) gen / maxGeneration);
                child1.mutate(adaptiveMutation);
                child2.mutate(adaptiveMutation);

                newPop.getChromosomes()[i] = child1;
                if (i + 1 < populationSize)
                    newPop.getChromosomes()[i + 1] = child2;
            }

            newPop.evaluateAll(ciphertext);
            Chromosome best = newPop.getBest();
            if (best.getFitness() < globalBest.getFitness()) {
                globalBest = new Chromosome(best);
            }
            finalAverageFitness = newPop.getAverageFitness();
            System.out.printf("Generation %3d | Best Fitness: %.4f | Best Key: %s | Avg Fitness: %.4f%n",
                    gen, best.getFitness(), best.getKeyAsString(), finalAverageFitness);

            pop = newPop;
        }

        Chromosome refined = new Chromosome(globalBest);
        for (int i = 0; i < 50; i++) {
            Chromosome neighbor = new Chromosome(refined);
            neighbor.mutate(0.02);
            neighbor.evaluateFitness(ciphertext);
            if (neighbor.getFitness() < refined.getFitness()) {
                refined = neighbor;
            }
        }
        globalBest = refined;

        System.out.println("\nFINAL RESULT");
        System.out.println("Best key found: " + globalBest.getKeyAsString() +
                " | Best fitness: " + globalBest.getFitness()+" | Avg fitness:"+pop.getAverageFitness());

        return globalBest;
    }
}

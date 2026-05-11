package decryptGA;
import java.util.Random;
import java.util.Arrays;

/**
 * Population class holds a group of possible keys (chromosomes).
 * Each key is tested on the ciphertext, and better ones survive.
 */
public class Population {
    private Chromosome[] chromosomes;  // all keys
    private int populationSize;        // number of keys
    private static Random random = new Random();

    /**
     * Sets a fixed random seed for repeatable results.
     * @param seed value for random number generator
     */
    public static void setSeed(long seed) {
        random = new Random(seed);
    }

    /**
     * Creates an initial random population of keys.
     * @param populationSize number of chromosomes
     * @param keyLength length of each key
     */
    public Population(int populationSize, int keyLength) {
        this.populationSize = populationSize;
        chromosomes = new Chromosome[populationSize];
        for (int i = 0; i < populationSize; i++) {
            chromosomes[i] = new Chromosome(keyLength);
        }
    }

    /**
     * Evaluates all chromosomes using the given ciphertext.
     * The population is sorted so that the best chromosome comes first.
     * @param ciphertext encrypted text to test on
     */
    public void evaluateAll(String ciphertext) {
        for (Chromosome c : chromosomes) {
            c.evaluateFitness(ciphertext);
        }
        Arrays.sort(chromosomes);
    }

    /**
     * Returns the best chromosome (lowest fitness score).
     * @return best performing chromosome
     */
    public Chromosome getBest() {
        return chromosomes[0];
    }

    /**
     * Returns a random chromosome from the population.
     * Used in selection and crossover steps.
     * @return randomly chosen chromosome
     */
    public Chromosome getRandom() {
        return chromosomes[random.nextInt(chromosomes.length)];
    }

    /**
     * Calculates the average fitness of the whole population.
     * @return average fitness value
     */
    public double getAverageFitness() {
        double total = 0;
        for (Chromosome c : chromosomes) {
            total += c.getFitness();
        }
        return total / populationSize;
    }

    /**
     * Returns the array of all chromosomes.
     * @return all chromosomes in current population
     */
    public Chromosome[] getChromosomes() {
        return chromosomes;
    }


}

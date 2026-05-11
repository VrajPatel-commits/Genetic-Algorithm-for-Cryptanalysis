package decryptGA;
import java.util.Random;

/**
 * Represents a chromosome in a genetic algorithm for cryptographic key discovery.
 * Each chromosome contains a sequence of genes (characters) that form a potential decryption key.
 */
public class Chromosome implements Comparable<Chromosome> {
    private char[] genes;
    private double fitness;
private static final char[] alphabets = {
        'e','e','e','e','a','a','a','a','o','o','o','i','i','i','u','u','u',
        't','t','n','n','s','s','r','r','h','h','l','l','d','d','c','c',
        'm','m','f','g','p','b','y','w',
        'v','k','j','x','q','z',
        '-'
};
    private static Random random = new Random();

    /**
     * Sets the random number generator seed for reproducible results.
     *
     * @param seed The seed value for random number generation
     */
    public static void setSeed(long seed) {
        random = new Random(seed);
    }

    /**
     * Creates a new chromosome with random genes of specified length.
     *
     * @param keylength The length of the key to be generated
     */
    public Chromosome(int keylength) {
        genes= new char[keylength];
        for (int i = 0; i < keylength; i++) {
            genes[i] = alphabets[random.nextInt(alphabets.length)];
        }
        fitness=Double.MAX_VALUE;
    }

    /**
     * Creates a new chromosome by copying genes and fitness from another chromosome.
     *
     * @param copy The chromosome to copy from
     */
    public Chromosome(Chromosome copy){
        this.genes=copy.genes.clone();
        this.fitness=copy.fitness;
    }

    /**
     * Evaluates the fitness of this chromosome using the provided ciphertext.
     *
     * @param cipertext The encrypted text to evaluate fitness against
     */
    public void evaluateFitness(String cipertext){
        this.fitness=Evaluation.advancedFitness(getKeyAsString(),cipertext);
    }

    /**
     * Returns the fitness value of this chromosome.
     *
     * @return The fitness value
     */
    public double getFitness(){
        return fitness;
    }

    /**
     * Returns the array of genes representing the chromosome.
     *
     * @return Array of characters representing the genes
     */
    public char[] getGenes(){
        return genes;
    }

    /**
     * Converts the genes array to a string representation.
     *
     * @return String representation of the chromosome's genes
     */
    public String getKeyAsString(){
        return new String(genes);
    }

    /**
     * Mutates genes based on the given mutation rate.
     * Each gene can be randomly changed to a different character.
     *
     * @param mutationRate Probability of each gene being mutated
     */
    public void mutate(double mutationRate){
        for(int i=0;i<genes.length;i++){
            if(random.nextDouble()< mutationRate){
                genes[i]= alphabets[random.nextInt(alphabets.length)];
            }
        }
    }


    @Override
    /**
     * Compares this chromosome with another based on fitness.
     * @param other The chromosome to compare with
     * @return Negative if this chromosome is better, positive if worse, zero if equal
     */
    public int compareTo(Chromosome other) {
        return Double.compare(this.fitness,other.fitness);
    }

}

package decryptGA;

import java.nio.file.*;
import java.io.IOException;

/**
 * Main runner class for the GA decryption assignment.
 * It loads both datasets, runs experiments with different parameters,
 * and prints the best keys and decrypted previews.
 */
public class main {

    public static void main(String[] args) throws IOException {

        String[] dataFiles = { "data/Data1.txt","data/Data2.txt" };

        int populationSize = 100;
        int elitismCount = 2;
        int maxGenerations = 200;

        String[] crossTypes = { "uniform","onepoint","three" };
        double[] crossRates = { 1.0, 0.9, 0.95 };
        double[] mutRates = { 0.0, 0.1, 0.05 };
        long[] seeds = { 101, 202, 303, 404, 505 };

        Files.createDirectories(Path.of("results"));

        logCSV("Dataset,Crossover,CrossoverRate,MutationRate,Seed,BestFitness,Average Fitness,BestKey,Decrypted Text");

        for (String dataFile : dataFiles) {

            String content = Files.readString(Path.of(dataFile)).trim();
            String[] parts = content.split("\n", 2);
            int keyLength = Integer.parseInt(parts[0].trim());
            String ciphertext = parts[1].replaceAll("\\s+", "").toLowerCase();

            System.out.println("DATASET: " + dataFile);
            System.out.println("Key Length: " + keyLength + " | Text Size: " + ciphertext.length());

            log("results/GA_output_log.txt",
                    "\n\nDATASET: " + dataFile + " | Key Length: " + keyLength + " \n");

            for (String crossType : crossTypes) {
                for (double cRate : crossRates) {
                    for (double mRate : mutRates) {
                        for (long seed : seeds) {

                            System.out.printf(
                                    "%s | CRate=%.0f%% | MRate=%.0f%% | Seed=%d | Dataset=%s\n",
                                    crossType, cRate * 100, mRate * 100, seed, dataFile
                            );

                            Chromosome.setSeed(seed);
                            Population.setSeed(seed);
                            GA.setSeed(seed);

                            GA ga = new GA(populationSize, keyLength, mRate, elitismCount, maxGenerations);
                            ga.setCrossoverType(crossType);
                            ga.setCrossoverRate(cRate);

                            Chromosome best = ga.runGA(ciphertext, seed);
                            String decrypted = Evaluation.decrypt(best.getKeyAsString(), ciphertext);
                            String decyptedText = decrypted.substring(0, Math.min(200, decrypted.length())).replace(",", " ");
                            double avgFitness = ga.getFinalAverageFitness();
                            System.out.println("Decrypted Text: " + decyptedText + "...");

                            log("results/GA_output_log.txt",
                                    String.format(
                                            "%s | CRate=%.0f%% | MRate=%.0f%% | Seed=%d | BestFit=%.5f | AvgFit=%.5f | Key=%s | Decrypted Text=%s",
                                            crossType, cRate * 100, mRate * 100, seed, best.getFitness(),avgFitness ,
                                            best.getKeyAsString(), decyptedText
                                    )
                            );

                            logCSV(
                                    dataFile + "," +
                                            crossType + "," +
                                            cRate + "," +
                                            mRate + "," +
                                            seed + "," +
                                            best.getFitness() + "," +
                                            avgFitness + "," +
                                            best.getKeyAsString() + "," +
                                            decyptedText
                            );

                        }
                    }
                }
            }
        }

        System.out.println("\nAll experiments completed successfully.");
        log("results/GA_output_log.txt", "\n=== ALL EXPERIMENTS COMPLETED ===\n");
    }

    /**
     * Append text to a results file for saving experiment logs.
     */
    private static void log(String fileName, String text) {
        try {
            Files.write(
                    Path.of(fileName),
                    (text + System.lineSeparator()).getBytes(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.out.println("Logging failed: " + e.getMessage());
        }
    }

    /**
     * Append line to a CSV results file.
     */
    private static void logCSV(String line) {
        try {
            Files.write(
                    Path.of("results/GA_results.csv"),
                    (line + System.lineSeparator()).getBytes(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.out.println("CSV Logging Failed: " + e.getMessage());
        }
    }
}
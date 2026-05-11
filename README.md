Author: Vraj Patel, vrajpatel9870@gmail.com,xe23qd@brocku.ca
Genetic Algorithm for Cryptanalysis


 1. Overview

 This project implements a Genetic Algorithm (GA) to perform cryptanalysis on two encrypted datasets (Data1.txt and
 Data2.txt). The GA evolves candidate keys to minimize a language-based fitness score after decryption.

 The implementation includes:
   - Tournament Selection
   - Uniform and One-Point Crossover
   - Adaptive Mutation
   - Elitism
   - Local Search Refinement
   - Advanced fitness function integrating letter & bigram frequencies


 2. Project Structure

 src/
   decryptGA/
      Chromosome.java :Represents a candidate key.Stores the gene sequence and computes/holds fitness.
      Population.java :Handles selection, sorting by fitness, and elitism operations
      GA.java         :Performs selection, crossover, mutation, population replacement, and triggers local refinement.
      Evaluation.java :Provided baseline fitness + decryption
            advancedFitness():Improved fitness (letter + bigram scoring)
      main.java       :entry point, controls experimental runs

 data/
    Data1.txt
    Data2.txt

 results/
    GA_output_log.txt      :run logs in text format
    GA_results.csv         :run logs in structured data for statistical analysis / Excel



 3. Compilation Instructions
    Using Terminal:
    - javac decryptGA/*.java
    - java decryptGA.main

    Using IntelliJ IDEA / VS Code:
    - Open the project folder.
    - Open decryptGA/main.java
    - Click the Run button

 4. Changing Parameters

 All parameter settings are defined at the top of main.java:

     int populationSize
     int elitismCount
     int maxGenerations
     String[] crossTypes
     double[] crossRates
     double[] mutRates
     long[] seeds

 Adjust these values to perform additional experiments.


 6. Output Files

 results/GA_output_log.txt
     Contains  summaries including final keys and decrypted samples.

 results/GA_results.csv
     Contains structured results for all runs:
         Dataset, Crossover, CrossoverRate, MutationRate, Seed, BestFitness, BestKey, Preview

 This file is suitable for:
   - Plotting convergence graphs
   - Computing summary statistics
   - Performing t-tests / Mann–Whitney U tests


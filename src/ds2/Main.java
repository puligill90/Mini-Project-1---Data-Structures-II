package ds2;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Scanner;
import java.time.LocalTime;

/*
 *  CREATED BY: Kenny Mauricio Davila Castellanos
 *       FOR : DATA STRUCTURES II
 *   DO NOT REDISTRIBUTE!
 *
 *  MODIFIED BY: [Naga Pulligilla and Oleksandr Shepeliuk]
 * */

public class Main {

    private static final int NUM_SAMPLES = 5;
    private static final String[] TYPE_NAMES =  {"HashMap", "treeMap"};

    public static void part_one(String[] filenames, String query_filename) {
        // TODO: IMPLEMENT THIS


        ArrayList<String> queries;

        //time indexing + Searching for every file, with both backends
        try {
            //load queries

            queries = loadQueryFile(query_filename);
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + e.getMessage());
            return;
        }

        System.out.println("Queries loaded: " + queries.size());

        int[] types = {CallDB.IndexHashMap, CallDB.IndexTreeMap}; //two backends to test
        //3d arrays to store every timing
        double[][][] index_times = new double[types.length][filenames.length][NUM_SAMPLES];
        double[][][] search_times = new double[types.length][filenames.length][NUM_SAMPLES];
        int[] file_sizes = new int[filenames.length];


        //loop over the 5 files
        for (int i = 0; i < filenames.length; i++) {
            ArrayList<PhoneCall> calls;
            try {
                calls = PhoneCall.loadPhoneCallFile(filenames[i]);

            } catch (FileNotFoundException e) {
                System.out.println("Data not found " + e.getMessage());
                return;
            }
            file_sizes[i] = calls.size();
            System.out.println();
            System.out.println("File: " + filenames[i] + "Calls loaded: " + calls.size());


            //5 runs each k is the sample number
            for (int j = 0; j < types.length; j++) {
                for (int k = 0; k < NUM_SAMPLES; k++) {
                    double[] result = index_and_validate(calls, queries, types[j], k + 1);

                    index_times[j][i][k] = result[0];
                    search_times[j][i][k] = result[1];
                }
            }


        }

        System.out.println();
        print_stats_table("Index Time (ms)", file_sizes, index_times);
        System.out.println();
        print_stats_table("Search Time (ms)", file_sizes, search_times);
    }



    //added run number that part one passes in ask+1
    private static double[] index_and_validate(ArrayList<PhoneCall> calls, ArrayList<String> all_queries, int index_type, int run){

        CallDB db = new CallDB(index_type);


        //clock before indexing and after,timed indexing
        long start = System.nanoTime();
        db.indexCalls(calls);
        long end = System.nanoTime();
        double index_ms = (end - start)/ 1_000_000.0;

        //timed searching
        start = System.nanoTime();
        int valid = db.validateSourceNumbers(all_queries);
        end = System.nanoTime();
        double search_ms = (end - start)/ 1_000_000.0;

        int invalid = all_queries.size() - valid;

        //print after timers stop
        System.out.printf(" %s run %d | unique sources: %d | index: %.3f ms | valid: %d | invalid: %d | search: %.3f ms%n",
                TYPE_NAMES[index_type], run, db.size(), index_ms, valid, invalid, search_ms);

        return new double[]{index_ms, search_ms};
    }

    private static void print_stats_table(String title, int[] sizes, double[][][] times){
        System.out.println(title);
        System.out.println("\t\tHashMap\t\t\t\t        \tTreeMap");
        System.out.println("Size\tMin    \tMax    \tMean\tMedian\tMin   \tMax   \tMean\tMedian");
        for (int f = 0; f < sizes.length; f++){
            StringBuilder row = new StringBuilder().append(sizes[f]);
            for (int t = 0; t < times.length; t++){
                double[] samples = times[t][f].clone();
                Arrays.sort(samples);
                double sum = 0;
                for (double v : samples) sum+= v;
                double mean = sum / samples.length;
                int n = samples.length;
                double median = (n % 2 == 1) ? samples[n/2] :
                        (samples[n/2-1] + samples[n/2])/2.0;
                row.append(String.format("\t%.3f\t%.3f\t%.3f\t%.3f", samples[0], samples[n-1], mean, median));
            }
            System.out.println(row);

        }
    }



    private static ArrayList<String> loadQueryFile(String filename) throws FileNotFoundException {
        // TODO: IMPLEMENT THIS
        // HINT: check how files are loaded in previous homeworks!
        ArrayList<String> arr = new ArrayList<>();
        Scanner in = new Scanner(new File(filename));


        while (in.hasNextLine()){
            String line = in.nextLine();
            arr.add(line);

        }




        return arr;
    }


    public static void part_two(String filename, String[] area_codes){


        ArrayList<PhoneCall> calls;
        try{
            calls = PhoneCall.loadPhoneCallFile(filename); //loading the file

        }
        catch (FileNotFoundException e){
            System.out.println("Data file nt found: ");
            return;
        }

        //range queries need sorted keys
        CallDB db = new CallDB(CallDB.IndexTreeMap);
        db.indexCalls(calls);

        //labeling output
        for (String code : area_codes){
            System.out.println("Area code " + code);
            db.printPhoneRangeStats("(" + code + ")-00-00000",
                    "(" + code + ")-99-99999");
        }


        // TODO: IMPLEMENT THIS
    }

    public static void part_three(String filename, LocalDate start_date, LocalDate end_date, int min_calls) throws FileNotFoundException {
        // TODO: IMPLEMENT THIS
        ArrayList<PhoneCall> QueryFile = PhoneCall.loadPhoneCallFile(filename);

        CallDB calls = new CallDB(0);
        calls.indexCallsInDateRange(QueryFile, start_date, end_date);
        HashMap<String, Integer> Source_area_c0de = calls.countCallsBySourceAreaCode();
        HashMap<String,Integer> Destination_area_c0de = calls.countCallsByDestinationAreaCode();

        System.out.println("Are code from which more than "+min_calls+" calls were made between "+start_date+" and "+end_date+":");
        for (Map.Entry<String, Integer> entry : Source_area_c0de.entrySet()){
            if (entry.getValue() > min_calls){
                System.out.println(entry.getKey()+": "+entry.getValue());
            }

        }
        System.out.println("Area code which received more that "+min_calls+" calls between "+start_date+" and "+end_date+":");
        for (Map.Entry<String, Integer> entry : Destination_area_c0de.entrySet()){
            if (entry.getValue() > min_calls){
                System.out.println(entry.getKey()+": "+entry.getValue());
            }
        }


    }
    public static void main(String[] args) throws FileNotFoundException {
        // The MAIN function is given to you, no changes needed

        // Calling the first part of the project
        String[] data_filenames = new String[]{
                "calls_4K.csv", "calls_16K.csv", "calls_64K.csv", "calls_256K.csv", "calls_1M.csv"
        };
        String query_filename = "phone_queries.txt";
        part_one(data_filenames, query_filename);

        // Calling the second part of the project
        String part2_filename = "calls_1M.csv";
        String[] part2_area_codes = new String[]{"22", "27", "35", "41", "47", "50", "58", "63", "72", "76"};
        part_two(part2_filename, part2_area_codes);

        // Calling the third part of the project
        String part3_filename = "calls_1M.csv";
        LocalDate part3_start_date = LocalDate.parse("01/01/1982", DateTimeFormatter.ofPattern("MM/dd/uuuu"));
        LocalDate part3_end_date = LocalDate.parse("12/31/1982", DateTimeFormatter.ofPattern("MM/dd/uuuu"));
        int part3_min_calls = 2200;
        part_three(part3_filename, part3_start_date, part3_end_date, part3_min_calls);
    }
}

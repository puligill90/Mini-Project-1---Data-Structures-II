package ds2;

import java.time.LocalDate;
import java.util.*;

/*
 *  CREATED BY: Kenny Mauricio Davila Castellanos
 *       FOR : DATA STRUCTURES II
 *   DO NOT REDISTRIBUTE!
 *
 *  MODIFIED BY: [Oleksandr Shepeliuk and Naga Pulligilla]
 * */


public class CallDB {
    // This is given !!! do NOT CHANGE!
    public static final int IndexHashMap = 0;
    public static final int IndexTreeMap = 1;

    // TODO: your class attributes here!
    private int current_type;
    private AbstractMap<String, SourcePhoneCalls> index; //variable can hold either


    public CallDB(int index_type){
        // TODO: IMPLEMENT THIS
        this.current_type = index_type;
        if (index_type == IndexHashMap){
            this.index = new HashMap<>();
        }else {
            this.index = new TreeMap<>();
        }
    }

    public int size(){
        // TODO: IMPLEMENT THIS
        return index.size();
    }

    public void indexCalls(ArrayList<PhoneCall> all_calls) {
        // TODO: IMPLEMENT THIS
        for (int i = 0; i < all_calls.size(); i++) {
            PhoneCall x = all_calls.get(i); //grab it once so we dont keep calling
            if (!index.containsKey(x.source_number)) { //numbers not seen before
                SourcePhoneCalls call = new SourcePhoneCalls(x.source_number);
                call.add(x);
                index.put(x.source_number, call);
            } else {
                index.get(x.source_number).add(x);
            }
        }
    }



    public void indexCallsInDateRange(ArrayList<PhoneCall> all_calls, LocalDate start_date, LocalDate end_date){
        // TODO: IMPLEMENT THIS
        for (int i = 0; i < all_calls.size(); i++) {
            PhoneCall x = all_calls.get(i);//current
            if (x.inDateRange(start_date, end_date)) {//skip unless it falls inside the range
                if (!index.containsKey(x.source_number)) {
                    SourcePhoneCalls call = new SourcePhoneCalls(x.source_number);
                    call.add(x);
                    index.put(x.source_number, call);
                } else {
                    index.get(x.source_number).add(x);
                }
            }
        }
    }

    public int validateSourceNumbers(ArrayList<String> all_queries){
        // TODO: IMPLEMENT THIS
        int count = 0;
        for (String i : all_queries){
            if(index.containsKey(i)){
                count++;
            }
        }
        return count;
    }

    public void printPhoneRangeStats(String min_key, String max_key) {
        // TODO: IMPLEMENT THIS

        if (current_type == IndexHashMap) {
            throw new RuntimeException("printPhoneRangeStats requires a treemap index");
        }


        TreeMap<String, SourcePhoneCalls> treeMap = (TreeMap<String, SourcePhoneCalls>) index; //from type abstract map
        NavigableMap<String, SourcePhoneCalls> range = treeMap.subMap(min_key, true, max_key, true);

        int total_calls = 0;
        long total_seconds = 0;

        HashSet<String> unique_destinations = new HashSet<>(); //set ignores duplicates


        //for each ource number in the range, each cal and length
        for (SourcePhoneCalls group : range.values()) {
            for (PhoneCall call : group.getCalls()) {
                total_calls++;
                total_seconds += call.duration;
                unique_destinations.add(call.destination_number);
            }
        }

        double total_hours = total_seconds / 3600.0;
        // TODO: PRINT THE COMPUTED VALUES INSTEAD OF ???
        System.out.println(" -> Total phone numbers in range: " + range.size());
        System.out.println(" -> Total calls made: " + total_calls);
        System.out.println(" -> Total unique numbers called: " + unique_destinations.size());
        System.out.printf(" -> Total hours in calls: %.2f%n", total_hours);

    }
    public HashMap<String, Integer> countCallsBySourceAreaCode() {
        // TODO: IMPLEMENT THIS
        HashMap<String, Integer> count = new HashMap<>();
        for (SourcePhoneCalls call : index.values()) {
            String areaCode = call.calls.get(0).getSourceAreaCode();//all calls in group share one source
            if (!count.containsKey(areaCode)) {
                count.put(areaCode, call.calls.size());
            } else {
                count.put(areaCode, count.get(areaCode) + call.calls.size());

            }
        }
        return count;
    }




    public HashMap<String, Integer> countCallsByDestinationAreaCode(){
        // TODO: IMPLEMENT THIS
        HashMap<String, Integer> count = new HashMap<>();
        for(SourcePhoneCalls call : index.values()){
            for (PhoneCall i : call.calls){
                String D_areaCode = i.getDestinationAreaCode();
                if(!count.containsKey(D_areaCode)){
                    count.put(D_areaCode, 1);

                }else{
                    count.put(D_areaCode, count.get(D_areaCode) + 1);
                }

            }
        }
        return count;
    }
}
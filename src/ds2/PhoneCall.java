package ds2;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.WeakHashMap;

/*
 *  CREATED BY: Kenny Mauricio Davila Castellanos
 *       FOR : DATA STRUCTURES II
 *   DO NOT REDISTRIBUTE!
 *
 *  MODIFIED BY: [Oleksandr Shepeliuk]
 * */

public class PhoneCall {
    // TODO: your class attributes here!
    public final String source_number;
    public final String destination_number;
    public final LocalDate date;
    public final LocalTime time;
    public final int duration;


    public PhoneCall(String source_number, String destination_number, LocalDate date, LocalTime time, int duration){
        // TODO: IMPLEMENT THIS
        this.source_number = source_number;
        this.destination_number = destination_number;
        this.date = date;
        this.time = time;
        this.duration = duration;
    }

    public boolean inDateRange(LocalDate start_date, LocalDate end_date){
        // TODO: IMPLEMENT THIS
        if (!start_date.isAfter(this.date) && !end_date.isBefore(date)){
            return true;
        }
        return false;
    }

    public String getSourceAreaCode(){
        // TODO: IMPLEMENT THIS
        return  source_number.substring(1, 3);
    }

    public String getDestinationAreaCode(){
        // TODO: IMPLEMENT THIS
        return destination_number.substring(1, 3);
    }

    public static PhoneCall fromString(String phone_call_str){
        // TODO: IMPLEMENT THIS
        DateTimeFormatter dateFormatterDate =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");
        DateTimeFormatter dateFormatterTime =
                DateTimeFormatter.ofPattern("HH:mm:ss");

        String[] objects = phone_call_str.split(",");
        PhoneCall newCall = new PhoneCall(objects[0], objects[1], LocalDate.parse(objects[2], dateFormatterDate),
                LocalTime.parse(objects[3], dateFormatterTime), Integer.parseInt(objects[4]));
        return newCall;
    }

    public static ArrayList<PhoneCall> loadPhoneCallFile(String filename) throws FileNotFoundException {
        // TODO: IMPLEMENT THIS
        // HINT: check how files are loaded in previous homeworks!
        ArrayList<PhoneCall> dataBase = new ArrayList<>();

        Scanner in = new Scanner(new File(filename));

        while (in.hasNextLine()){
            String phone_call = in.nextLine();
            dataBase.add(fromString(phone_call));
        }


        return dataBase;
    }
}
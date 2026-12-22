package ds2;

import java.util.ArrayList;

/*
 *  CREATED BY: Kenny Mauricio Davila Castellanos
 *       FOR : DATA STRUCTURES II
 *   DO NOT REDISTRIBUTE!
 *
 *  MODIFIED BY: [Oleksandr Shepeliuk]
 * */

public class SourcePhoneCalls {
    // TODO: your class attributes here!
    public final String source_number;
    ArrayList<PhoneCall> calls;

    public SourcePhoneCalls(String source_number){
        // TODO: IMPLEMENT THIS
        this.source_number = source_number;
        this.calls = new ArrayList<>();

    }

    public ArrayList<PhoneCall> getCalls(){
        // TODO: IMPLEMENT THIS
        return this.calls;
    }

    public void add(PhoneCall call){
        // TODO: IMPLEMENT THIS
        if (call.source_number.equals(this.source_number)){
            this.calls.add(call);
        }else {
            throw new IllegalArgumentException();
        }
    }
}
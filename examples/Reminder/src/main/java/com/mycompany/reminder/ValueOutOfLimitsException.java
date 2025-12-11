
package com.mycompany.reminder;


public class ValueOutOfLimitsException extends RuntimeException{
    public ValueOutOfLimitsException(String message){
        super(message);
    }
}

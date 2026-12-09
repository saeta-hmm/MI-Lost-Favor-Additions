package dev.saeta.milf.client.render_stuff;

import java.util.Locale;

public class TimerWidget extends GenericNumberTextWidget{
    public TimerWidget(int color) {
        super(color);
    }

    @Override
    protected String format(Number number) {
        double value = number.doubleValue();

        String numberString;
        if (stripDecimalPart) {
            numberString = String.format(Locale.ROOT, "%.0f", value);
        } else {
            numberString = String.format(Locale.ROOT, "%.2f", value);
        }

        return numberString;

    }
}

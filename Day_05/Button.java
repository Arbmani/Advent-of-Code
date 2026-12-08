public class Button {
    public enum Type {
        APPEND,
        MULTIPLY,
        DIVIDE,
        REPLACE,
        OCTAL,
        BACKSPACE
    }   

    private Type type;
    private int  firstValue;
    private int  secondValue;

    public Button(Type type, int firstValue, int secondValue) {
        this.type           = type;
        this.firstValue     = firstValue;
        this.secondValue    = secondValue;
    }

    public long press(long value){
        switch (type) {
            case APPEND:
                return value == 0 ? firstValue : value * 10 + firstValue;
            case MULTIPLY:
                return value * firstValue;
            case DIVIDE:
                return value / firstValue;
            case REPLACE:
                return Long.parseLong(String.valueOf(value).replace(String.valueOf(firstValue), String.valueOf(secondValue)));
            case OCTAL:
                return Long.parseLong(Long.toOctalString(value));
            case BACKSPACE:
                return value / 10;

            default:
                throw new IllegalStateException();
        }
    }
}

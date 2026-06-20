package robolang;

public final class Symbol {
    public enum Kind {
        VARIABLE, FUNCTION, CLASS, OBJECT
    }

    private final String name;
    private final String type;
    private final Kind kind;

    public Symbol(String name, String type, Kind kind) {
        this.name = name;
        this.type = type;
        this.kind = kind;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public Kind getKind() {
        return kind;
    }

    @Override
    public String toString() {
        return kind + " " + name + " : " + type;
    }
}

package robolang;

public abstract class CompilerComponent {
    private final String componentName;
    protected final ErrorHandler errorHandler;

    protected CompilerComponent(String componentName, ErrorHandler errorHandler) {
        this.componentName = componentName;
        this.errorHandler = errorHandler;
    }

    public String getComponentName() {
        return componentName;
    }
}

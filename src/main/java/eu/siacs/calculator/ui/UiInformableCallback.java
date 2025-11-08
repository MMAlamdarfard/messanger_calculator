package eu.siacs.calculator.ui;

public interface UiInformableCallback<T> extends UiCallback<T> {
    void inform(String text);
}

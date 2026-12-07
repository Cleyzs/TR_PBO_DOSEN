package siakad.util;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class BaseViewModel {

    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
    private String message = "";
    private boolean error = false;

    public void addPropertyChangeListener(PropertyChangeListener l) {
        pcs.addPropertyChangeListener(l);
    }

    public void removePropertyChangeListener(PropertyChangeListener l) {
        pcs.removePropertyChangeListener(l);
    }

    protected void firePropertyChange(String name, Object oldV, Object newV) {
        pcs.firePropertyChange(name, oldV, newV);
    }

    protected void setMessage(String text, boolean error) {
        this.message = text;
        this.error = error;
        pcs.firePropertyChange("message", null, text);
    }

    public String getMessage() {
        return message;
    }

    public boolean isError() {
        return error;
    }
}

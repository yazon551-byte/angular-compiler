package Classes.CodeGeneration;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class StateManager {
    private Map<String, Object> state;
    private List<StateChangeListener> listeners;
    private static StateManager instance;
    
    public interface StateChangeListener {
        void onStateChange(String key, Object oldValue, Object newValue);
    }
    
    private StateManager() {
        this.state = new HashMap<>();
        this.listeners = new CopyOnWriteArrayList<>();
    }
    
    public static StateManager getInstance() {
        if (instance == null) {
            instance = new StateManager();
        }
        return instance;
    }
    
    public void setState(String key, Object value) {
        Object oldValue = state.get(key);
        state.put(key, value);
        notifyListeners(key, oldValue, value);
    }
    
    public Object getState(String key) {
        return state.get(key);
    }
    
    public void addListener(StateChangeListener listener) {
        listeners.add(listener);
    }
    
    public void removeListener(StateChangeListener listener) {
        listeners.remove(listener);
    }
    
    private void notifyListeners(String key, Object oldValue, Object newValue) {
        for (StateChangeListener listener : listeners) {
            listener.onStateChange(key, oldValue, newValue);
        }
    }
    
    public String generateStateManagementCode() {
        StringBuilder code = new StringBuilder();
        
        code.append("// Angular-like State Management System\n");
        code.append("class StateManager {\n");
        code.append("    constructor() {\n");
        code.append("        this.state = new Map();\n");
        code.append("        this.listeners = new Set();\n");
        code.append("    }\n\n");
        
        code.append("    setState(key, value) {\n");
        code.append("        const oldValue = this.state.get(key);\n");
        code.append("        this.state.set(key, value);\n");
        code.append("        this.notifyListeners(key, oldValue, value);\n");
        code.append("    }\n\n");
        
        code.append("    getState(key) {\n");
        code.append("        return this.state.get(key);\n");
        code.append("    }\n\n");
        
        code.append("    addListener(listener) {\n");
        code.append("        this.listeners.add(listener);\n");
        code.append("    }\n\n");
        
        code.append("    removeListener(listener) {\n");
        code.append("        this.listeners.delete(listener);\n");
        code.append("    }\n\n");
        
        code.append("    notifyListeners(key, oldValue, newValue) {\n");
        code.append("        this.listeners.forEach(listener => {\n");
        code.append("            listener(key, oldValue, newValue);\n");
        code.append("        });\n");
        code.append("    }\n");
        code.append("}\n\n");
        
        code.append("// Global state manager instance\n");
        code.append("const stateManager = new StateManager();\n\n");
        
        return code.toString();
    }
} 
package common;

import java.io.Serializable;

public class Fruit implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Position position;
    private int value;
    private String symbol;
    private String id;
    
    private static final String[] FRUIT_SYMBOLS = {"①", "②", "③", "④", "⑤", "⑥", "⑦", "⑧", "⑨"};
    
    public Fruit(Position position, int value) {
        this.position = position;
        this.value = value;
        this.symbol = getSymbolForValue(value);
        this.id = System.currentTimeMillis() + "_" + position.hashCode();
    }
    
    private String getSymbolForValue(int value) {
        if (value > 0 && value <= 9) {
            return FRUIT_SYMBOLS[value - 1];
        }
        return String.valueOf(value);
    }
    
    public Position getPosition() {
        return position;
    }
    
    public int getValue() {
        return value;
    }
    
    public String getSymbol() {
        return symbol;
    }
    
    public String getId() {
        return id;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Fruit fruit = (Fruit) obj;
        return id.equals(fruit.id);
    }
    
    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
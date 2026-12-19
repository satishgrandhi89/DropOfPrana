package com.demo.model;
import java.util.*;

/** Row-backed model; typed accessors coexist with a read-only map for reusable JSP forms. */
public abstract class Entity {
    private final Map<String,Object> fields;
    protected Entity(Map<String,Object> fields) {
        this.fields=Collections.unmodifiableMap(new LinkedHashMap<>(fields));
    }
    public Object get(String key){return fields.get(key);}
    public String text(String key){return Objects.toString(get(key),"");}
    public long number(String key){Object v=get(key);return v instanceof Number n?n.longValue():v==null?0:Long.parseLong(v.toString());}
    public boolean flag(String key){Object v=get(key);return Boolean.TRUE.equals(v)||"1".equals(Objects.toString(v))||"true".equalsIgnoreCase(Objects.toString(v));}
    public long getId(){return number("id");}
    public Map<String,Object> toMap(){return fields;}
}

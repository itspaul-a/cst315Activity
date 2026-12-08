import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Entity
{
    private final String id;
    private final Map<String, AttributeValue> attributes;

    public Entity(String id, Map<String, AttributeValue> attributes)
    {
        this.id = id;
        this.attributes = Collections.unmodifiableMap(new LinkedHashMap<>(attributes));
    }

    public String getId()
    {
        return id;
    }

    public AttributeValue getAttribute(String name)
    {
        return attributes.get(name);
    }

    public Map<String, AttributeValue> getAttributes()
    {
        return attributes;
    }
}

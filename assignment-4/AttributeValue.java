import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class AttributeValue
{
    private final boolean isSet;
    private final String atomicValue;
    private final Set<String> setValues;

    private AttributeValue(boolean isSet, String atomicValue, Set<String> setValues)
    {
        this.isSet = isSet;
        this.atomicValue = atomicValue;
        this.setValues = setValues;
    }

    public static AttributeValue ofAtomic(String value)
    {
        if (value == null || value.isEmpty())
        {
            throw new IllegalArgumentException("Atomic attribute value cannot be empty.");
        }
        return new AttributeValue(false, value, Collections.emptySet());
    }

    public static AttributeValue ofSet(Set<String> values)
    {
        Objects.requireNonNull(values, "Set values cannot be null.");
        return new AttributeValue(true, null, Collections.unmodifiableSet(new LinkedHashSet<>(values)));
    }

    public static AttributeValue parse(String raw)
    {
        String trimmed = raw.trim();
        if (trimmed.startsWith("{"))
        {
            if (!trimmed.endsWith("}"))
            {
                throw new IllegalArgumentException("Malformed set value (missing '}'): " + raw);
            }
            return ofSet(parseSetElements(trimmed));
        }
        return ofAtomic(trimmed);
    }

    public static Set<String> parseSetElements(String setLiteral)
    {
        String trimmed = setLiteral.trim();
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}"))
        {
            throw new IllegalArgumentException("Expected set literal '{...}', got: " + setLiteral);
        }
        String inner = trimmed.substring(1, trimmed.length() - 1).trim();
        Set<String> elements = new LinkedHashSet<>();
        if (!inner.isEmpty())
        {
            for (String token : inner.split("\\s+"))
            {
                if (!token.isEmpty())
                {
                    elements.add(token);
                }
            }
        }
        return elements;
    }

    public boolean isSet()
    {
        return isSet;
    }

    public String getAtomicValue()
    {
        if (isSet)
        {
            throw new IllegalStateException("Attribute value is a set, not atomic.");
        }
        return atomicValue;
    }

    public Set<String> getSetValues()
    {
        if (!isSet)
        {
            throw new IllegalStateException("Attribute value is atomic, not a set.");
        }
        return setValues;
    }
}

import java.util.Collections;
import java.util.Set;

public class Condition
{
    public enum Operator
    {
        IN,
        CONTAINS
    }

    private final String attributeName;
    private final Operator operator;
    private final Set<String> targetSet;
    private final String targetValue;

    private Condition(String attributeName, Operator operator, Set<String> targetSet, String targetValue)
    {
        this.attributeName = attributeName;
        this.operator = operator;
        this.targetSet = targetSet;
        this.targetValue = targetValue;
    }

    public static Condition parse(String clause)
    {
        String trimmed = clause.trim();
        int inIdx = trimmed.indexOf('[');
        int containsIdx = trimmed.indexOf(']');

        if (inIdx != -1 && containsIdx == -1)
        {
            String attr = trimmed.substring(0, inIdx).trim();
            String rhs = trimmed.substring(inIdx + 1).trim();
            if (attr.isEmpty())
            {
                throw new IllegalArgumentException("Missing attribute name in condition: " + clause);
            }
            Set<String> set = Collections.unmodifiableSet(AttributeValue.parseSetElements(rhs));
            return new Condition(attr, Operator.IN, set, null);
        }

        if (containsIdx != -1 && inIdx == -1)
        {
            String attr = trimmed.substring(0, containsIdx).trim();
            String rhs = trimmed.substring(containsIdx + 1).trim();
            if (attr.isEmpty() || rhs.isEmpty() || rhs.startsWith("{"))
            {
                throw new IllegalArgumentException("Invalid ']' condition: " + clause);
            }
            return new Condition(attr, Operator.CONTAINS, Collections.emptySet(), rhs);
        }

        throw new IllegalArgumentException("Invalid condition syntax: " + clause);
    }

    public boolean evaluate(Entity entity)
    {
        AttributeValue val = entity.getAttribute(attributeName);
        if (val == null)
        {
            return false;
        }
        if (operator == Operator.IN)
        {
            return !val.isSet() && targetSet.contains(val.getAtomicValue());
        }
        return val.isSet() && val.getSetValues().contains(targetValue);
    }
}

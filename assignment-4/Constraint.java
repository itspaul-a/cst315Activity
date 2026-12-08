public class Constraint
{
    public enum Operator
    {
        SUPSETEQ,
        IN,
        CONTAINS,
        EQUALS
    }

    private final String userAttr;
    private final Operator operator;
    private final String resourceAttr;

    private Constraint(String userAttr, Operator operator, String resourceAttr)
    {
        this.userAttr = userAttr;
        this.operator = operator;
        this.resourceAttr = resourceAttr;
    }

    public static Constraint parse(String clause)
    {
        String trimmed = clause.trim();
        Operator foundOp = null;
        int opIndex = -1;

        for (int i = 0; i < trimmed.length(); i++)
        {
            char ch = trimmed.charAt(i);
            Operator candidate = null;
            if (ch == '>')
            {
                candidate = Operator.SUPSETEQ;
            }
            else if (ch == '[')
            {
                candidate = Operator.IN;
            }
            else if (ch == ']')
            {
                candidate = Operator.CONTAINS;
            }
            else if (ch == '=')
            {
                candidate = Operator.EQUALS;
            }

            if (candidate != null)
            {
                if (foundOp != null)
                {
                    throw new IllegalArgumentException("Multiple operators in constraint: " + clause);
                }
                foundOp = candidate;
                opIndex = i;
            }
        }

        if (foundOp == null)
        {
            throw new IllegalArgumentException("Missing operator in constraint: " + clause);
        }

        String lhs = trimmed.substring(0, opIndex).trim();
        String rhs = trimmed.substring(opIndex + 1).trim();
        if (lhs.isEmpty() || rhs.isEmpty())
        {
            throw new IllegalArgumentException("Incomplete constraint: " + clause);
        }

        return new Constraint(lhs, foundOp, rhs);
    }

    public boolean evaluate(Entity subject, Entity resource)
    {
        AttributeValue subVal = subject.getAttribute(userAttr);
        AttributeValue resVal = resource.getAttribute(resourceAttr);
        if (subVal == null || resVal == null)
        {
            return false;
        }

        switch (operator)
        {
            case SUPSETEQ:
                return subVal.isSet() && resVal.isSet()
                        && subVal.getSetValues().containsAll(resVal.getSetValues());
            case IN:
                return !subVal.isSet() && resVal.isSet()
                        && resVal.getSetValues().contains(subVal.getAtomicValue());
            case CONTAINS:
                return subVal.isSet() && !resVal.isSet()
                        && subVal.getSetValues().contains(resVal.getAtomicValue());
            case EQUALS:
                return !subVal.isSet() && !resVal.isSet()
                        && subVal.getAtomicValue().equals(resVal.getAtomicValue());
            default:
                return false;
        }
    }
}

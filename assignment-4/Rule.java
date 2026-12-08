import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Rule
{
    private final List<Condition> subjectConditions;
    private final List<Condition> resourceConditions;
    private final Set<String> actions;
    private final List<Constraint> constraints;

    public Rule(
            List<Condition> subjectConditions,
            List<Condition> resourceConditions,
            Set<String> actions,
            List<Constraint> constraints)
    {
        this.subjectConditions = Collections.unmodifiableList(subjectConditions);
        this.resourceConditions = Collections.unmodifiableList(resourceConditions);
        this.actions = Collections.unmodifiableSet(new LinkedHashSet<>(actions));
        this.constraints = Collections.unmodifiableList(constraints);
    }

    public boolean permits(Entity subject, Entity resource, String action)
    {
        if (!actions.contains(action))
        {
            return false;
        }
        for (Condition cond : subjectConditions)
        {
            if (!cond.evaluate(subject))
            {
                return false;
            }
        }
        for (Condition cond : resourceConditions)
        {
            if (!cond.evaluate(resource))
            {
                return false;
            }
        }
        for (Constraint cons : constraints)
        {
            if (!cons.evaluate(subject, resource))
            {
                return false;
            }
        }
        return true;
    }
}

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AbacPolicy
{
    private final Map<String, Entity> subjects;
    private final Map<String, Entity> resources;
    private final List<Rule> rules;

    public AbacPolicy(Map<String, Entity> subjects, Map<String, Entity> resources, List<Rule> rules)
    {
        this.subjects = Collections.unmodifiableMap(new LinkedHashMap<>(subjects));
        this.resources = Collections.unmodifiableMap(new LinkedHashMap<>(resources));
        this.rules = Collections.unmodifiableList(rules);
    }

    public boolean isPermitted(String subjectId, String resourceId, String action)
    {
        Entity subject = subjects.get(subjectId);
        Entity resource = resources.get(resourceId);
        if (subject == null || resource == null || action == null || action.isEmpty())
        {
            return false;
        }
        for (Rule rule : rules)
        {
            if (rule.permits(subject, resource, action))
            {
                return true;
            }
        }
        return false;
    }

    public Map<String, Entity> getSubjects()
    {
        return subjects;
    }

    public Map<String, Entity> getResources()
    {
        return resources;
    }

    public List<Rule> getRules()
    {
        return rules;
    }
}

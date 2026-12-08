import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AbacParser
{
    public static AbacPolicy parse(Path policyPath) throws IOException
    {
        List<String> lines = Files.readAllLines(policyPath, StandardCharsets.UTF_8);
        Map<String, Entity> subjects = new LinkedHashMap<>();
        Map<String, Entity> resources = new LinkedHashMap<>();
        List<Rule> rules = new ArrayList<>();

        boolean seenRule = false;

        for (int idx = 0; idx < lines.size(); idx++)
        {
            int lineNum = idx + 1;
            String line = lines.get(idx).trim();
            if (line.isEmpty() || line.startsWith("#"))
            {
                continue;
            }

            try
            {
                if (line.startsWith("userAttrib(") && line.endsWith(")"))
                {
                    if (seenRule)
                    {
                        throw new IllegalArgumentException("userAttrib must precede all rule statements.");
                    }
                    String body = extractBody(line, "userAttrib(");
                    Entity subject = parseEntity(body, "uid");
                    subjects.put(subject.getId(), subject);
                }
                else if (line.startsWith("resourceAttrib(") && line.endsWith(")"))
                {
                    if (seenRule)
                    {
                        throw new IllegalArgumentException("resourceAttrib must precede all rule statements.");
                    }
                    String body = extractBody(line, "resourceAttrib(");
                    Entity resource = parseEntity(body, "rid");
                    resources.put(resource.getId(), resource);
                }
                else if (line.startsWith("rule(") && line.endsWith(")"))
                {
                    seenRule = true;
                    String body = extractBody(line, "rule(");
                    rules.add(parseRule(body));
                }
                else
                {
                    throw new IllegalArgumentException("Unrecognized statement: " + line);
                }
            }
            catch (IllegalArgumentException e)
            {
                throw new IllegalArgumentException("Parse error on line " + lineNum + ": " + e.getMessage(), e);
            }
        }

        return new AbacPolicy(subjects, resources, rules);
    }

    private static String extractBody(String line, String prefix)
    {
        return line.substring(prefix.length(), line.length() - 1).trim();
    }

    private static Entity parseEntity(String body, String idAttrName)
    {
        if (body.isEmpty())
        {
            throw new IllegalArgumentException("Missing entity identifier.");
        }
        String[] parts = body.split(",", -1);
        String id = parts[0].trim();
        if (id.isEmpty())
        {
            throw new IllegalArgumentException("Empty entity identifier.");
        }

        Map<String, AttributeValue> attributes = new LinkedHashMap<>();
        attributes.put(idAttrName, AttributeValue.ofAtomic(id));

        for (int i = 1; i < parts.length; i++)
        {
            String assignment = parts[i].trim();
            if (assignment.isEmpty())
            {
                continue;
            }
            int eqIdx = assignment.indexOf('=');
            if (eqIdx <= 0 || eqIdx == assignment.length() - 1)
            {
                throw new IllegalArgumentException("Invalid attribute assignment: " + assignment);
            }
            String attrName = assignment.substring(0, eqIdx).trim();
            String rawValue = assignment.substring(eqIdx + 1).trim();
            attributes.put(attrName, AttributeValue.parse(rawValue));
        }

        return new Entity(id, attributes);
    }

    private static Rule parseRule(String body)
    {
        String[] parts = body.split(";", -1);
        if (parts.length != 4)
        {
            throw new IllegalArgumentException("Expected 4 semicolon-separated parts in rule, found " + parts.length);
        }

        List<Condition> subConds = parseConditions(parts[0]);
        List<Condition> resConds = parseConditions(parts[1]);
        Set<String> actions = AttributeValue.parseSetElements(parts[2]);
        List<Constraint> constraints = parseConstraints(parts[3]);

        return new Rule(subConds, resConds, actions, constraints);
    }

    private static List<Condition> parseConditions(String section)
    {
        List<Condition> conditions = new ArrayList<>();
        String trimmed = section.trim();
        if (trimmed.isEmpty())
        {
            return conditions;
        }
        for (String clause : trimmed.split(",", -1))
        {
            String c = clause.trim();
            if (!c.isEmpty())
            {
                conditions.add(Condition.parse(c));
            }
        }
        return conditions;
    }

    private static List<Constraint> parseConstraints(String section)
    {
        List<Constraint> constraints = new ArrayList<>();
        String trimmed = section.trim();
        if (trimmed.isEmpty())
        {
            return constraints;
        }
        for (String clause : trimmed.split(",", -1))
        {
            String c = clause.trim();
            if (!c.isEmpty())
            {
                constraints.add(Constraint.parse(c));
            }
        }
        return constraints;
    }
}

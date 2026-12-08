import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class myabac
{
    public static void main(String[] args)
    {
        if (args.length != 2)
        {
            System.err.println("Usage: java myabac <policy-file.abac> <requests-file.txt>");
            System.exit(1);
        }

        Path policyPath = Path.of(args[0]);
        Path requestsPath = Path.of(args[1]);

        try
        {
            AbacPolicy policy = AbacParser.parse(policyPath);
            List<String> requestLines = Files.readAllLines(requestsPath, StandardCharsets.UTF_8);

            for (int i = 0; i < requestLines.size(); i++)
            {
                String line = requestLines.get(i).trim();
                if (line.isEmpty() || line.startsWith("#"))
                {
                    continue;
                }

                String[] fields = line.split(",", -1);
                if (fields.length != 3)
                {
                    System.err.println("Invalid request format on line " + (i + 1) + ": " + line);
                    System.exit(1);
                }

                String subId = fields[0].trim();
                String resId = fields[1].trim();
                String action = fields[2].trim();

                boolean permitted = policy.isPermitted(subId, resId, action);
                System.out.println(permitted ? "Permit" : "Deny");
            }
        }
        catch (IOException e)
        {
            System.err.println("Error reading input file: " + e.getMessage());
            System.exit(1);
        }
        catch (IllegalArgumentException e)
        {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}

//Foundation AI Generated
//Personally, went through to understand and tweak

import java.util.ArrayList;
import java.util.List;

//Shared helper for all the *Tests files.
//Prints every check as it runs, grouped into sections that each explain what they prove,
//then a summary. Exits with code 1 if anything failed, so a script can tell a failing run
//from a passing one.
public final class TestReport {
    //how many failing items to list under one grouped check before summarising the rest
    private static final int MAX_FAILURES_SHOWN = 5;

    private final String suiteName;
    private int passed = 0;
    private int failed = 0;

    public TestReport(String suiteName) {
        this.suiteName = suiteName;
        System.out.println("=== " + suiteName + " ===");
    }

    //starts a new section: a title plus one line on what the section proves
    public void section(String title, String why) {
        System.out.println();
        System.out.println(title);
        System.out.println("  (" + why + ")");
    }

    //records and prints one check
    public void check(boolean ok, String description) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "  [PASS] " : "  [FAIL] ") + description);
    }

    //starts a grouped check: many small items (e.g. all 18 moves) reported as one line
    public Group group(String description) {
        return new Group(description);
    }

    //prints the summary, and exits with code 1 if any check failed
    public void finish() {
        System.out.println();
        System.out.println(suiteName + ": " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    //Collects many results and reports them as a single line, e.g. "[PASS] every move x4 (18/18)".
    //Failing items are listed underneath. An inner (non-static) class, so it can report to its TestReport.
    public final class Group {
        private final String description;
        private final List<String> failures = new ArrayList<>();
        private int total = 0;

        private Group(String description) {
            this.description = description;
        }

        //records one item; the name is only printed if the item fails
        public void check(boolean ok, String item) {
            total++;
            if (!ok) {
                failures.add(item);
            }
        }

        //reports the whole group as one check. An empty group fails, so a loop
        //that accidentally ran zero times can't pass silently.
        public void finish() {
            int ok = total - failures.size();
            TestReport.this.check(total > 0 && failures.isEmpty(), description + " (" + ok + "/" + total + ")");
            for (int i = 0; i < Math.min(failures.size(), MAX_FAILURES_SHOWN); i++) {
                System.out.println("         - " + failures.get(i));
            }
            if (failures.size() > MAX_FAILURES_SHOWN) {
                System.out.println("         - ... and " + (failures.size() - MAX_FAILURES_SHOWN) + " more");
            }
        }
    }
}

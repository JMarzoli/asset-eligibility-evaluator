# asset-eligibility-evaluator

This repo contains my solution to the Asset Eligibility case study (the assignment is in `requirements.pdf`, in the root of the repo). It's a small Java API to define eligibility filters, combine them and check whether an asset matches. Plain Java 21, no runtime dependencies.

## Quick start

You need Java 21 or later and Maven.

```
mvn test                                           # run the tests
mvn compile
java -cp target/classes io.github.jmarzoli.Main    # run the example
```

## Example

The example from the assignment:

```java
Map<String, String> sensor = new HashMap<>();
sensor.put("zone", "Lombardy-Plant-A");
sensor.put("isOnline", "true");
sensor.put("batteryLevel", "85");
sensor.put("firmwareVersion", "2.4.1");

Filter eligibility = new And(
        new Comparison(new Property("zone"), new EqualTo(), new Value("Lombardy-Plant-A")),
        new Comparison(new Property("isOnline"), new EqualTo(), new Value("true")),
        new Comparison(new Property("batteryLevel"), new GreaterThanOrEqualTo(), new Value("20")));

eligibility.matches(sensor);       // true
sensor.put("batteryLevel", "10");
eligibility.matches(sensor);       // false

System.out.println(eligibility);
// (zone = "Lombardy-Plant-A" AND isOnline = "true" AND batteryLevel >= "20")
```

## Design

### Domain model

Reading the requirements, four concepts look like obvious candidates for classes:

- **asset**: the thing being evaluated, it has a set of properties
- **property**: a single named value of an asset, e.g. `batteryLevel = "85"`
- **filter**: a condition an asset is tested against. It answers "does this asset match?"
- **comparison operator**: compares two values. It answers "how do these two values compare?"

But the assignment says an asset has to be a `Map<String, String>`, so the asset is the map and a property is one of its entries: no class needed for them. What's left are filters and comparison operators, plus the operands a comparison works on: a property of the asset (`Property` is just a reference by name, the value stays in the map) or a fixed value. That's how the code is split, in the `filter`, `comparison` and `operand` packages.

AND, OR and NOT are filters as well, not comparison operators: they combine other filters instead of comparing values.

### How filters are represented and composed

Every filter implements `Filter`, which has a single method, `boolean matches(Map<String, String> asset)`. There are two kinds:

- **leaf filters**: `Comparison(left, operator, right)` compares two operands with a comparison operator. Each side is an `Operand`, either `Property("batteryLevel")` or `Value("20")`, so the same filter covers a property against a fixed value and two properties of the asset (e.g. `currentTemperature <= maxAllowedTemperature`). `PropertyExists(property)` checks that the asset has the property. `AlwaysMatch` and `NeverMatch` match every asset or none: they're the explicit way to say "no requirements" or "nothing is eligible", and that's also why an empty `And`/`Or` is rejected instead of silently meaning one of the two
- **composite filters**: `And`, `Or` and `Not` combine other filters. `And` and `Or` take any number of filters, so you don't need to nest them just to put three conditions together

Since the composites are filters too, you can nest them as deep as you want (it's the Composite pattern). `toString()` prints the whole expression, which is how I covered the "meaningful string representation" requirement:

```
(zone = "Lombardy-Plant-A" OR (firmwareVersion >= version "2.4.1" AND NOT currentTemperature >= "80"))
```

Filters are immutable, and `And`/`Or` evaluate their filters in order and stop as soon as the result is decided.

I pulled the operands out of the comparison filter on purpose. With one filter class per kind of comparison (property vs value, property vs property, ...) every new source of values would mean another almost identical filter, and the classes would multiply with the combinations. With operands, a new source is one small class that works with every operator: "current temperature at least 5 degrees below the max" would only need a `Minus` operand (not in the code, it's just to show the idea):

```java
new Comparison(new Property("currentTemperature"), new LessThanOrEqualTo(),
        new Minus(new Property("maxAllowedTemperature"), new Value("5")))
```

### Operators implemented, and why

- `EqualTo`: required by the assignment. It's case-insensitive and uses `equalsIgnoreCase` instead of `toLowerCase()`, which depends on the default locale.
- `GreaterThanOrEqualTo` and `LessThanOrEqualTo`: numeric. These two cover the "at least" and "at most" cases (battery at least 20%, `currentTemperature <= maxAllowedTemperature`). Both extend `NumericComparisonOperator`, which parses the values as `BigDecimal`, so `"20.0"` equals `"20"` and there's no floating point weirdness. Strict `>` and `<` would be one line each, so I didn't add them.
- `VersionAtLeast`: not in the requirements. I added it to check that the design holds for values that are neither text nor numbers: `"2.10.0"` is newer than `"2.4.1"`, but alphabetically it comes first. The assignment mentions "updated firmware version" in the context, so it felt like a realistic one.

### Missing properties and invalid values

My rule is: if a condition can't be checked, it doesn't match.

| Case | Behaviour |
|---|---|
| Property missing from the asset, or mapped to `null` | treated as missing: no match, for comparisons (on either side) and for `PropertyExists` |
| Not a valid number for a numeric operator (`"abc"`, `" 85"`, `"85%"`) | no match |
| Not a valid version for `VersionAtLeast` (`"2.4.1-beta"`) | no match |
| Property names | case-sensitive: `Zone` and `zone` are different properties |
| String equality | case-insensitive: `"TRUE"` equals `"true"` |
| `And` / `Or` with no filters | rejected, `IllegalArgumentException` |
| `null` filter, property, operator or value | rejected, `NullPointerException` |
| `null` asset passed to `matches` | `NullPointerException` |

One consequence to keep in mind: `NOT (zone = "X")` matches an asset that has no zone at all, because the inner filter doesn't match. I preferred plain true/false over a third "unknown" state to keep the model simple (more on this in the trade-offs). If that's not what you want, you can say it explicitly: `(zone EXISTS AND NOT zone = "X")`.

### Adding a new operator

Implement `ComparisonOperator` (`test(left, right)` and `symbol()`). If it's numeric, extend `NumericComparisonOperator` instead and you only write the comparison. For example, strict greater than:

```java
public final class GreaterThan extends NumericComparisonOperator {

    @Override
    protected boolean holds(int comparison) {
        return comparison > 0;
    }

    @Override
    public String symbol() {
        return ">";
    }

}
```

Nothing else changes: `Comparison` and the logical filters work with it as they are. Same for a new kind of operand (like the `Minus` above) or a new kind of filter: one new class implementing `Operand` or `Filter`.

## Testing

`mvn test` runs everything (JUnit 6). There are 107 tests, 172 cases counting the inputs of the parameterized ones.

- One test class per production class, in the same packages. The operators use parameterized tests, so each one is basically a table of inputs and expected results.
- The logical filters are tested in isolation with stub filters: one that always matches, one that never does, and one that fails the test if it gets evaluated, which is how I check short-circuiting. `Comparison` uses a fake operator that records what it receives, to check the order of the two sides and that the operator isn't even called when a side has no value.
- The number parsing rules are tested once, in `NumericComparisonOperatorTest` through a test-only subclass, so the `>=` and `<=` tests only cover their own comparison.
- `AssetEligibilityScenarioTest` uses real filters on real maps: the example from the assignment (battery 85, 10 and exactly 20), a nested filter, two-property comparisons (temperature against its maximum, firmware against a minimum version), and the `NOT` on a missing property next to how `PropertyExists` avoids it.
- Every row of the table in "Missing properties and invalid values" has at least one test.

## Trade-offs and possible evolutions

- **true/false instead of three-valued logic.** Simple to reason about, but it's why `NOT` matches assets that are missing the property. An "unknown" result would fix that, at the cost of more complexity in every filter. For now, combining the condition with `PropertyExists` is the explicit way around it.
- **Operators work on raw strings.** Each operator decides how to read the values, which is what made `VersionAtLeast` possible without touching anything else. The price is that values get parsed on every evaluation.
- **Operands as their own abstraction.** One `Comparison` filter covers property vs value, property vs property and even value vs property, and a new kind of operand (a computed value, a property with a default, ...) works with every operator without new filters. The price is three more types and noisier construction (`new Comparison(new Property(...), ..., new Value(...))`), and nothing stops you from comparing two fixed values, which is pointless but harmless.
- **Invalid fixed values aren't caught early.** `batteryLevel >= "twenty"` builds fine and just never matches. Validating the value when the filter is created would be the next step.
- **Building filters with `new` is a bit verbose.** A few static factory methods (`and(...)`, `property("batteryLevel")`, `value("20")`, ...) would make it read better, especially with the operands.

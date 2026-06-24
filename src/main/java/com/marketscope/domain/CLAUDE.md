# CLAUDE.md — domain module

Referenced by every feature spec · this is the innermost architectural layer (see `specs/app_spec.md` §4)

## Module-Specific Rules

This package holds the rule/policy/validator classes that encode the business rules from
`docs/business-case.md` §4 directly — at least 4 such files are required by §7.2 of the rubric:

- `domain/user/LastAdminGuard.java`
- `domain/order/OrderLifecyclePolicy.java`
- `domain/order/FundsCheckPolicy.java`
- `domain/watchlist/WatchlistLimitPolicy.java`
- `domain/portfolio/PnlCalculator.java`

`domain` has **zero** dependencies on `controller`, `service`, or `repository` packages in any module —
it is the innermost layer and depends on nothing else in this codebase (only JDK + BigDecimal +
java.time). This is the literal assertion in `tests/architecture/LayeringRuleTest.java`; a domain class
importing anything from `..service..` or `..controller..` fails CI.

Every class in this package must be unit-testable with zero Spring context — no `@Autowired`, no
`@Service`, no Spring annotations at all. If a domain rule needs a dependency, it's injected as a plain
constructor parameter (interface), not a Spring bean lookup.

# Contributing

Thanks for your interest in improving LogisticsApp. Contributions should be
focused, clearly explained, and validated before they are submitted.

## Before you start

- Check existing issues and pull requests for related work.
- For a substantial change, open an issue first to agree on the scope.
- Never include passwords, tokens, private data, or a real `.env` file.

## Development setup

1. Install JDK 25 and MySQL 8 or later.
2. Copy `.env.example` to `.env` and configure a local database account.
3. Set up a development database using `database/logistics.sql`.
4. Run the application with `.\mvnw.cmd javafx:run`.

Use test data only. Keep the local `.env` out of commits.

## Making changes

- Follow the existing Java, JavaFX, FXML, and CSS conventions.
- Keep each change narrowly scoped and preserve existing behavior unless the
  change intentionally updates it.
- If changing database structure or behavior, update the SQL setup and explain
  compatibility or migration steps in the README.
- Keep FXML controller references and resource paths consistent with the
  `com.logisticsapp` package.
- Add focused tests for new or corrected behavior.

## Validation

Run the test suite before submitting:

```powershell
.\mvnw.cmd clean test
```

Also check FXML/resource references and review the diff for accidental files
or secrets. If a database-backed change cannot be tested locally, state that
clearly in the pull request.

## Pull requests

Include:

- The problem being addressed and a concise description of the change.
- Relevant issue links, if applicable.
- Tests and manual checks performed, including limitations.
- Screenshots for visible UI changes, using only non-sensitive test data.

Be open to review feedback and keep follow-up changes related to the proposal.
Project participation is governed by [the Code of Conduct](CODE_OF_CONDUCT.md).

# Changelog

## Unreleased

- Require a valid, unique email when registering or replacing users; login now
  accepts the email as its single identifier instead of a username-or-email
  value.
- Document the updated registration request payload in the README.
- Return `201 Created` when creating a loan and `204 No Content` without a
  response body when deleting a book, author, or user.
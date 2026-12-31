# Changelog

## Unreleased

- Rename the book genre field from `gender` to `genre` across JSON, Java DTOs,
  the entity, and the database; rename the filter route to
  `/books/genre/{genre}`. Migration `V3` preserves existing values. This is a
  breaking API change for the next major version.
- Require a valid, unique email when registering or replacing users; login now
  accepts the email as its single identifier instead of a username-or-email
  value.
- Document the updated registration request payload in the README.
- Return `201 Created` when creating a loan and `204 No Content` without a
  response body when deleting a book, author, or user.
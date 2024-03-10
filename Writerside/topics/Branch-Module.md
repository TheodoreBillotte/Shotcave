# Branch Module

## Description
The branch is a module that allow you to declare multiple times a same module, because as we are using the YAML format, we can't declare multiple times the same module.

## Example
```yaml
mob:
  on-spawn:
    branch:
      SAY_HELLO: # This is the name of the branch (it can be anything)
        broadcast: "Hello :)"
      SAY_GOODBYE:
        broadcast: "Goodbye :)"
```
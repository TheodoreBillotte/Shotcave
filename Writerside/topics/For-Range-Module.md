# For Range Module

## Description
The range for loop is a for loop that will call the submodules for each number in the range.

## Parameters
- `range`: The range of the for loop.
  - `start`: The start of the range. (default: 0)
  - `end`: The end of the range. (default: 0)
  - `step`: The step of the range. (default: 1)
- `varname`: The name of the variable that will be used to store the current number in the range. (default: "index")

## Variables
There are specific variables for this event that you can use to customize the mob's behavior.
You can access the `index` variables to get information about the range.

## Example
The following example will broadcast "Hello :)" 5 times.
```yaml
mob:
  on-spawn:
    for:
      type: range # The type of the for loop (default: range)
      # If you only want to specify the end of the range, you can use the following syntax:
      # range: 5
      # But this is a more general syntax:
      range:
        start: 0
        end: 5
        step: 1
      varname: index # index is the default value
      broadcast: "Hello :) #{index}"
```
HHow to calculate.

The easiest way to get started is simply to press "Calculate" in the quadratic equation example.
Under the question mark button, you will find an overview of available mathematical symbols, functions, constants, and predefined variables.

- **Formulas:** You can have several. A variable is assigned a single result that can be used in subsequent formulas.
- **Commands:** Are always at the top level of an expression. Always return a result. Can also control the flow.
- **Variables:** Use the predefined variables (`res` shows the last result), or define your own before the equals sign.
- **Separators:** Always use `;` between expressions and between function parameters.
- **Line breaks and comments:** The calculator ignores line breaks, and you can add comments to the code.
- **Loops:** Everything between `repeat;` and `until(boolean expression);` is repeated.
- **Table view:** The `print` command with a variable number of parameters displays a table below the input field.
- **Results:** All calculated variable values are displayed at the bottom.

It is recommended to use copy and paste with a plain text editor.
All input and calculations are lost once your session expires or you leave the page.
You can use the same technique to copy from the results back into the input field.
Remember that everything is either functions or simple variable assignments.
The calculator is a floating-point calculator, also for boolean expressions (`false = 0`, `true = 1`).
The table view cannot pick up whether a variable is boolean, whereas the variable view does.

However, you still have access to logical operations that return true (1) or false (0).
You can continue calculating with true and false as if they were regular numbers.
The simple assumptions are that >=0.5 is true, and <0.5 or NaN is false.
When storing values in a Boolean variable, it is normalized to 0 and 1.
The return type of the expression defines the variable type (Boolean or Double) when displayed.

You can use Norwegian `,` or English `.` as the decimal separator.
Implicit multiplication is allowed in some common use cases.

**Negative numbers cannot have a space after minus.**

Tip: `select (x > 0 ; sin(x); cos(x));`
The select function is how you achieve conditional calculations.

**Remember to end each statement with a semicolon.**

Without a semicolon, separate expressions are interpreted as one combined expression.
Trigonometric functions use radians by default, but can be set to degrees using the `radians` variable.

```
radians = false;
sin(90)
```

Without the semicolon, this is interpreted as `radians = false * sin(90)`,
which assigns 0 (false) to radians instead of calculating sin(90) in degrees.

Table view on screen (See also the braking distance template):
```
x = 0;
print("x";"y";"note");
repeat;
   x=x+1;
   y=x^2;
   if (y > 10);
      print(x;y;"large");
   else;
      print(x;y;"small");
   endif;
until(x >= 5);
```

The example also shows some control flow commands. 

### About the calculator

Parts:
- Preparse: Simple syntax checks and tokenization
- Parse: Reordering tokens using a recursive parser into an instruction list for RPN, including a statement parser. 
- Calculate: Executing RPN calculations on the stack using the RPN instruction list
- Variables: You can use floating-point variables in parsing and calculation
- Board: A digital board where multiple expressions are calculated in sequence, including simple loops
- Results: Display of variables with calculated values from the board, and table view from print commands

The parser returns a compiled list of tokens to be used for subsequent calculations.
This provides the foundation for repeatable calculations without reparsing mathematical formulas.
With repeatable calculations, it is easy to extend with graphics; including time-based simulations based on physical laws.
Results are only stored temporarily and not in any database. 
I call this simple script language for Ask, 
named after the Norwegian forest cat architect on the chair next to me. 
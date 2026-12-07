#pip install z3-solver

from z3 import *
import re
import os


INPUT_PATH = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../../../resources/aoc_2026/day7.txt')


def parse_line(line):
    """Return ('at', name, (x, y)) | ('rel', name, other, (dx, dy)) | ('between', name, a, b)."""
    if m := re.fullmatch(r'(\w+) is at (-?\d+),(-?\d+)', line):
        return 'at', m[1], (int(m[2]), int(m[3]))
    if m := re.fullmatch(r'(\w+) is ([+-]\d+),([+-]\d+) from (\w+)', line):
        return 'rel', m[1], m[4], (int(m[2]), int(m[3]))
    if m := re.fullmatch(r'(\w+) is between (\w+) and (\w+)', line):
        return 'between', m[1], m[2], m[3]
    raise ValueError(f'Cannot parse: {line}')


def solve_axis(statements, axis, target):
    """Build equations for one axis (0 = X/row, 1 = Y/col) and solve for target."""
    solver = Solver()
    variables = {}

    def var(name):
        if name not in variables:
            variables[name] = Real(f'{name}_{"xy"[axis]}')
        return variables[name]

    for st in statements:
        kind, name = st[0], st[1]
        if kind == 'at':
            solver.add(var(name) == st[2][axis])
        elif kind == 'rel':
            solver.add(var(name) == var(st[2]) + st[3][axis])
        else:  # between = midpoint
            solver.add(2 * var(name) == var(st[2]) + var(st[3]))

    if solver.check() != sat:
        return None, False

    value = solver.model().eval(var(target))
    # Check the value is forced: no other model may give a different value
    solver.push()
    solver.add(var(target) != value)
    unique = solver.check() != sat
    solver.pop()
    return value, unique


def solve(input_text, target='X'):
    statements = [parse_line(l.strip()) for l in input_text.strip().split('\n') if l.strip()]
    result = []
    for axis, label in [(0, 'X/row'), (1, 'Y/col')]:
        value, unique = solve_axis(statements, axis, target)
        if value is None:
            print(f'{label}: no solution (equations inconsistent)')
            return None
        print(f'{label}: {value}' + ('' if unique else '  (NOT unique - underdetermined)'))
        result.append(value)
    return result


if __name__ == '__main__':
    with open(INPUT_PATH) as f:
        puzzle_input = f.read()
        result = solve(puzzle_input, 'X')
        print(f'Answer: {result}')

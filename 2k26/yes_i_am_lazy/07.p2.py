import z3

def parse_position(raw_position):
    return [int(x) for x in raw_position.split(",")]

def annotate(*args):
    return [(z3.Real(f"{name}_x"), z3.Real(f"{name}_y")) for name in args]

solver = z3.Solver()
input = open("../inputs/d07.txt", "r")

for line in input:
    match line.split():
        case [node, "is", "at", position]:
            x, y = parse_position(position)
            (nx, ny), = annotate(node)
            solver.add(nx == x, ny == y)
        case [node, "is", shift, "from", other]:
            dx, dy = parse_position(shift)
            (ox, oy), (nx, ny), = annotate(other, node)
            solver.add(nx == ox + dx, ny == oy + dy)
        case [node, "is", "between", a, "and", b]:
            (nx, ny), (ax, ay), (bx, by), = annotate(node, a, b)
            solver.add(nx == (ax + bx)/2, ny == (ay + by)/2)

solver.check()
model = solver.model()
(Xx, Xy), = annotate("X")
print("p2: %s,%s" % (model[Xx], model[Xy]))

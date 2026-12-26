package ir;

import java.util.Set;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;

import temp.*;

public class IrCommandBinop extends IrCommand {
  public enum Op {
    PLUS, MINUS, TIMES, DIVIDE, LT, GT, EQ, AND, OR
  }

  public Map<Op, String> mapping = new HashMap<>(Map.of(Op.PLUS, "+",
      Op.MINUS, "-",
      Op.TIMES, "*",
      Op.DIVIDE, "/",
      Op.LT, "<",
      Op.GT, ">",
      Op.EQ, "==",
      Op.AND, "&&",
      Op.OR, "||"));

  public Temp t1;
  public Temp t2;
  public Temp dst;
  public Op op;

  public IrCommandBinop(Temp dst, Temp t1, Temp t2, Op op) {
    this.dst = dst;
    this.t1 = t1;
    this.t2 = t2;
    this.op = op;
  }

  public Set<VarId> uses() {
    Set<VarId> s = new HashSet<VarId>();
    s.add(VarId.temp(t1.getSerialNumber()));
    s.add(VarId.temp(t2.getSerialNumber()));
    return s;
  }

  public Set<VarId> defs() {
    Set<VarId> s = new HashSet<VarId>();
    s.add(VarId.temp(dst.getSerialNumber()));
    return s;

  }

  public String toString() {
    return dst + " := " + t1 + " " + mapping.get(op) + " " + t2 + ";";

  }

}

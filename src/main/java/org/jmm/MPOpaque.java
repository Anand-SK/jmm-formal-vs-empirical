package org.jmm;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.II_Result;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

@JCStressTest @State
@Outcome(id="0, -1", expect=Expect.ACCEPTABLE, desc="Reader did not observe publication")
@Outcome(id="1, 42", expect=Expect.ACCEPTABLE, desc="Reader observed flag and data")
@Outcome(id="1, 0", expect=Expect.ACCEPTABLE, desc="Stale data after observing flag; investigate mode/spec")
@Outcome(expect=Expect.ACCEPTABLE_INTERESTING, desc="Other outcome; inspect carefully")

public class MPOpaque { 
    int data, flag; 
    final VarHandle DATA, FLAG;
    { 
        try { 
            DATA = MethodHandles.lookup().findVarHandle(MPOpaque.class, "data", int.class);
            FLAG = MethodHandles.lookup().findVarHandle(MPOpaque.class, "flag", int.class);
        }
        catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @Actor public void writer() {
        DATA.set(this, 42);
        FLAG.setOpaque(this, 1);
    }
    
    @Actor public void reader(II_Result r) {
        int r1 = (int) FLAG.getOpaque(this);
        int r2 = (r1 == 1) ? (int) DATA.get(this) : -1;
        r.r1 = r1;
        r.r2 = r2;
    }
}

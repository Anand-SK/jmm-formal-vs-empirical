package org.jmm;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.II_Result;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

@JCStressTest @State
@Outcome(id="0, 0", expect=Expect.ACCEPTABLE, desc="Store-buffering outcome")
@Outcome(id="0, 1", expect=Expect.ACCEPTABLE, desc="One thread observes the other's write")
@Outcome(id="1, 0", expect=Expect.ACCEPTABLE, desc="One thread observes the other's write")
@Outcome(id="1, 1", expect=Expect.ACCEPTABLE, desc="Both threads observe the other's write")
@Outcome(expect=Expect.ACCEPTABLE_INTERESTING, desc="Other outcome")

public class SBOpaque {
    int x, y;
    final VarHandle X, Y;
    {
        try {
            X = MethodHandles.lookup().findVarHandle(SBOpaque.class,"x",int.class);
            Y=MethodHandles.lookup().findVarHandle(SBOpaque.class,"y",int.class);
        }
        catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @Actor public void actor1(II_Result r) {
        X.setOpaque(this, 1);
        int r1 = (int) Y.getOpaque(this);
        r.r1 = r1;
    }
 
    @Actor public void actor2(II_Result r) {
        Y.setOpaque(this, 1);
        int r2 = (int) X.getOpaque(this);
        r.r2 = r2;
    }
}

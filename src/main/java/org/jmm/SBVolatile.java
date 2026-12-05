package org.jmm;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.II_Result;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

@JCStressTest @State
@Outcome(id="0, 0", expect=Expect.FORBIDDEN, desc="Both volatile reads see initial values")
@Outcome(id="0, 1", expect=Expect.ACCEPTABLE, desc="One thread observes the other's write")
@Outcome(id="1, 0", expect=Expect.ACCEPTABLE, desc="One thread observes the other's write")
@Outcome(id="1, 1", expect=Expect.ACCEPTABLE, desc="Both threads observe the other's write")
@Outcome(expect=Expect.ACCEPTABLE_INTERESTING, desc="Other outcome")

public class SBVolatile { 
    int x, y;
    final VarHandle X, Y;
    {
        try {
            X = MethodHandles.lookup().findVarHandle(SBVolatile.class,"x",int.class);
            Y = MethodHandles.lookup().findVarHandle(SBVolatile.class,"y",int.class);
        }
        catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @Actor public void actor1(II_Result r) {
        X.setVolatile(this, 1);
        int r1 = (int) Y.getVolatile(this);
        r.r1 = r1;
    }

    @Actor public void actor2(II_Result r) {
        Y.setVolatile(this, 1);
        int r2 = (int) X.getVolatile(this);
        r.r2 = r2;
    }
}

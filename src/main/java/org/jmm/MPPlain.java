package org.jmm;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.II_Result;

@JCStressTest @State
@Outcome(id="0, -1", expect=Expect.ACCEPTABLE, desc="Reader did not observe publication")
@Outcome(id="1, 42", expect=Expect.ACCEPTABLE, desc="Reader observed flag and data")
@Outcome(id="1, 0", expect=Expect.ACCEPTABLE, desc="Stale data after observing flag; investigate mode/spec")
@Outcome(expect=Expect.ACCEPTABLE_INTERESTING, desc="Other outcome; inspect carefully")

public class MPPlain {
    int data, flag;
    
    @Actor public void writer() { 
        data = 42;
        flag = 1;
    }
    
    @Actor public void reader(II_Result r) {
        int r1 = flag;
        int r2 = (r1 == 1) ? data : -1;
        r.r1 = r1;
        r.r2 = r2;
    }
}

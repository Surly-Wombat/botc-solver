package com.cs2.g3.botc_solver.solver;
import java.util.*;

// TODO: add meta information
// so Z3 solver has weights to generate worlds

/* === INFORMATION ===
 * this class represents 1 piece of claimed information
 * complete with its containing limitation and the originating player
 * think of this as "Alice said she's the Washerwoman and that either Bob or Charlie are the Empath"
 * maybe Alice is telling the truth. maybe she's lying
 * game rules and drunk/poisoning effects are translated by GameHandler
 */
public class Information {
    private final Player origin;
    private final Limitation limit;

    // TODO: maybe split into private constructor + public special case?
    public Information (Player origin,
                        Limitation limit) {
        this.origin = origin;
        this.limit = limit;
    }

    public Limitation getLimitation() {
        return limit;
    }

    @Override
    public String toString() {
        return origin
            + " gave "
            + limit
            + ".";
    }
}

/* potential classes
   
  public class NumberInformation extends Information {
  private final int value;
  }

  public class PlayerPairInformation extends Information {
  private final Player first;
  private final Player second;
  }

  public class RoleInformation extends Information {
  private final Role;
  }
*/

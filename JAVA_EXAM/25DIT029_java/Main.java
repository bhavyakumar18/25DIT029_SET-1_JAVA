import java.util.*;
abstract class Membership {
    private final String id;
    private final String name;
    protected int months;
    private static int count=0;
    public abstract String type();
    protected abstract double monthlyFee();
    public Membership(String name,int months) {
    count++;
     if (months<1 || months>24)
    {
         throw new InvalidDurationException
     ("Invalid duration: "+ months +" allowed 1 to 24"); 
    }
    this.id = String.format("FC%03d",count);
    this.name = name;
    this.months = months;
    }
    public Membership(String name) {
        this(name, 1);
    }
    public String getId() 
    {
        return id;
    }
    public String getName() {
        return name;
    }
    public double totalFee() {
        return monthlyFee() * months;
    }
    public String receipt() 
    {
        return id+" "+name+" "+type()+" "+months+" month(s) Rs. "+String.format("%.2f", totalFee());
    }
    public static int getCreated() {
        return count;
    }
}

class BasicMembership extends Membership {
    public BasicMembership(String name, int months) {
        super(name,months);
    }
    public BasicMembership(String name) {
        this(name,1);
    }
    public String type() {
        return "BASIC";
    }
    protected double monthlyFee() {
        return 1000;
    }
}

interface Freezable {
    int MAX_DAYS=30;
    void freeze(int days) throws FreezeLimitException;
    int getFrozenDays();
}

class PremiumMembership extends Membership implements Freezable {
    private int frozenDays = 0;
    public PremiumMembership(String name, int months) {
        super(name,months);
    }
    public PremiumMembership(String name) {
        this(name,1);
    }
    public String type() {
        return "PREMIUM";
    }
    protected double monthlyFee() {
        return 2500;
    }
    public double totalFee() {
        double total=super.totalFee();
        if (months>=6) {
            total=(total-total*0.10);
        }
        return total;
    }
    public void freeze(int days) throws FreezeLimitException {
        int left=MAX_DAYS-frozenDays;
        if (days<= 0 || days>left) { throw new FreezeLimitException
                ("Freeze limit exceeded: only "+left+" days left");
        }
        frozenDays+=days;
    }
    public int getFrozenDays() {
        return frozenDays;
    }
}

class InvalidDurationException extends RuntimeException {
    public InvalidDurationException(String message) {
        super(message);
    }
}
class FreezeLimitException extends Exception {
    public FreezeLimitException(String message) {
        super(message);
    }
}
public class Main {
    public static void handleFreeze(Membership m, int days) {
        if (m instanceof Freezable) {
            Freezable f=(Freezable)m;
            try
            { f.freeze(days);
            System.out.println(m.getName() +": frozen "+f.getFrozenDays()+" day(s)");
            } catch (FreezeLimitException e) {
                System.out.println(m.getName()+": "+e.getMessage());
            }
        } else {
            System.out.println(m.getName() +": freezing not available for "+m.type());
        }
    }

    public static void main(String[] args) {
        Membership[] members = new Membership[4];
        members[0] = new BasicMembership("Asha", 3);
        members[1] = new BasicMembership("Ravi");
        members[2] = new PremiumMembership("Meera", 6);
        members[3] = new PremiumMembership("Karan", 12);
    for (Membership m : members) {
            System.out.println("Created: " + m.receipt());
    }
    try {
        Membership Tina = new BasicMembership("Tina", 0);
        } catch (InvalidDurationException e) {
            System.out.println("Rejected: "+e.getMessage());
        }
        handleFreeze(members[2],20);
        handleFreeze(members[2],15);
        handleFreeze(members[3],30);
        handleFreeze(members[0],10);
        double total=0;
        for (Membership m:members)
             {
            total += m.totalFee();
        }
     System.out.println("Memberships created: "+Membership.getCreated());
    System.out.printf("Total fees : Rs. %.2f%n",total);
    }
}

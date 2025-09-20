/* Testing a Concurrent Binary Search Trees with Fat_node */
import java.util.concurrent.ThreadLocalRandom;
import java.util.Map;

//import java.util.concurrent.atomic.AtomicInteger;
public class IntervalTree_Test{
	private static int RANGE;
	private static int THREADS;
	private static int PER_THREAD;
	private static int TIME;
	private static int PRE_FILL;

	//LockBasedJavaHashMap instance;
	ConcurrentIntervalTree instance;
	long []opCount;
	long totalOps;
	Thread []th;
	//public SortedList head,tail;
	long start;
	int s_Limit,i_Limit;

	public IntervalTree_Test(int num_threads, int range, int time, int pre_fill, int arg1, int arg2)
	{
		//instance=new LockBasedJavaHashMap();
		instance=new ConcurrentIntervalTree();
		THREADS=num_threads;
		RANGE=range;
		TIME=time;
		PRE_FILL=pre_fill;
		th=new Thread[num_threads];
		opCount=new long[num_threads];
		totalOps=0;
		s_Limit=arg1;
		i_Limit=arg2;
	}
	public void prefill() throws Exception{
		for(int i=0;i<1;i++)
		{
			th[i]=new Fill();
		}
		for(int i=0;i<1;i++)
		{
			th[i].start();
		}
		for(int i=0;i<1;i++)
		{
			th[i].join();
		}
	}


class Fill extends Thread
	{
		int PER_THREAD_PREFILL=RANGE/2;//((RANGE/100)*PRE_FILL)/THREADS;
		
		public void run()
		{	
		   
			//Random rd1=new Random();
			//System.out.println(" \nEntered elements: ");
			for(int i=0;i<PER_THREAD_PREFILL;)
			{
				int low = ThreadLocalRandom.current().nextInt(RANGE);
                int high = low + ThreadLocalRandom.current().nextInt(RANGE);
               // int pri = ThreadLocalRandom.current().nextInt();

                boolean ins = instance.insert(low, high); // Insert interval
                	if (ins) {i++;}

				
			}
			//instance.display();
		}
	}
	public void testParallel()throws Exception{
		for(int i=0;i<THREADS;i++)
		{
			th[i]=new AllMethods();
		}
		start=System.currentTimeMillis();
		 for(int i=0;i<THREADS;i++)
         {
            th[i].start();
         }
		 for(int i=0;i<THREADS;i++)
         {
            th[i].join();
         }
	}
	
 class AllMethods extends Thread {
        public void run() {
            long count = 0;
            long end = System.currentTimeMillis();
            int WARMUP_TIME = 5000;

            // Warm-up phase
            for (; (end - start) <= WARMUP_TIME; end = System.currentTimeMillis()) {
                int low = ThreadLocalRandom.current().nextInt(RANGE / 2);
                int high = low + ThreadLocalRandom.current().nextInt(RANGE / 2);
                instance.contains(low, high); // Check for overlap
            }

            end = System.currentTimeMillis();
            int TOTAL_TIME = WARMUP_TIME + TIME;

            // Test operations
            for (int i = 0; (end - start) <= TOTAL_TIME; i++) {
                if (i % 100 == 99) {
                    end = System.currentTimeMillis();
                }

                int chVal = ThreadLocalRandom.current().nextInt(99);
                int ch = (chVal < s_Limit) ? 0 : (chVal < i_Limit) ? 1 : 2;

                int low = ThreadLocalRandom.current().nextInt(RANGE / 2);
                int high = low + ThreadLocalRandom.current().nextInt(RANGE / 2);

                switch (ch) {
                    case 0: { // Search
                        instance.contains(low, high);
                        break;
                    }
                    case 1: { // Insert
                        //int pri = ThreadLocalRandom.current().nextInt();
                        instance.insert(low, high);
                        break;
                    }
                    case 2: { // Delete
                        instance.remove(low, high);
                        break;
                    }
                }

                count++;
            }

            opCount[ThreadID.get()] = count;
        }
    }

	public long totalOperations()
	{
		for(int i=0;i<THREADS;i++)
		{
			totalOps=totalOps+opCount[i];
		}
		return totalOps;
	}
	
	public void display()
	{
		
	//boolean ins1 = instance.invariantsChecking();
		//System.out.print("\n invariantsCheck = "+ins1+"\n");
		
		System.out.print("\n Height of the tree: "+ instance.height_of_Tree(instance.root)+"\n");

		//System.out.print("\n single Thread count: "+ instance.count+"\n");
	
	}
	
	public static void main(String[] args){ 
		int num_threads=Integer.parseInt(args[0]);
		int range=Integer.parseInt(args[1]);
		int time=Integer.parseInt(args[2]);
		int pre_fill=Integer.parseInt(args[3]);
		int s_Limit=Integer.parseInt(args[4]);
		int i_Limit=Integer.parseInt(args[5]);
		
		IntervalTree_Test ob=new IntervalTree_Test(num_threads,range,time,pre_fill,s_Limit,i_Limit);
		try{ ob.prefill(); }catch(Exception e){ System.out.println(e); }
		
		try{ob.testParallel(); }catch(Exception e){ System.out.println(e); }
		long total_Operations=ob.totalOperations();
		double throughput=(total_Operations/(1000000.0*time))*1000;// Millions of Operations per second
		System.out.println("\t:num_threads:"+num_threads+"\t:range:"+range+"\t:total_Operations:"+total_Operations+"\t:throughput:"+throughput+"\t");		
		ob.display();
		System.exit(num_threads);
		
	}
}	

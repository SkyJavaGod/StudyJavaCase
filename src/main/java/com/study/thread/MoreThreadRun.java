package com.study.thread;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import static com.study.thread.MoreThreadRun.threadLocal;

/**
 *
 * @author zwy01725436@alibabapictures.com
 * @version 1.0
 * @date 2025/9/29 11:51
 * @desc
 */
public class MoreThreadRun {

    static ThreadLocal<Integer> threadLocal = new ThreadLocal<>();



    public static void main(String[] args) {
        
        MyCallThread callThread = new MyCallThread(3);
        ThreadPoolExecutor poolExecutor = null;
        try {
            poolExecutor = new ThreadPoolExecutor(3, 5,
                    1L, TimeUnit.SECONDS,
                    new LinkedBlockingQueue<>(2000), new MyDeFaultThreadFactory()
            );
            int i = 0;
            List<Integer> res = new ArrayList<>();
            List<FutureTask>  callThreads = new ArrayList<>();
            threadLocal.set(0);
            while (i< 1000) {
                MyCallThread thread = new MyCallThread(i);

                FutureTask<Integer> featureTask = new FutureTask<>(thread);

                callThreads.add(featureTask);
                poolExecutor.submit(featureTask);
                i++;
            }
            System.out.println(Thread.currentThread().getName());
            Thread.sleep(1000);
            System.out.println(threadLocal.get());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
            if(poolExecutor != null){
                poolExecutor.shutdown();
            }

        }


    }
}

class MyCallThread implements Callable<Integer> {


    int i;

    public MyCallThread(int i) {
        this.i = i;
    }

    @Override
    public Integer call() throws Exception {
        System.out.println(threadLocal.get());
        threadLocal.set(i);
        return i/3;

    }
}

class MyDeFaultThreadFactory implements ThreadFactory {
    private static final AtomicInteger poolNumber = new AtomicInteger(1);
    private final ThreadGroup group;
    private final AtomicInteger threadNumber = new AtomicInteger(1);
    private final String namePrefix;

    MyDeFaultThreadFactory() {
        @SuppressWarnings("removal")
        SecurityManager s = System.getSecurityManager();
        group = (s != null) ? s.getThreadGroup() :
                Thread.currentThread().getThreadGroup();
        namePrefix = "pool-" +
                poolNumber.getAndIncrement() +
                "-thread-";
    }

    public Thread newThread(Runnable r) {
        Thread t = new Thread(group, r,
                namePrefix + threadNumber.getAndIncrement(),
                0);
        if (t.isDaemon())
            t.setDaemon(false);
        if (t.getPriority() != Thread.NORM_PRIORITY)
            t.setPriority(Thread.NORM_PRIORITY);
        return t;
    }
}

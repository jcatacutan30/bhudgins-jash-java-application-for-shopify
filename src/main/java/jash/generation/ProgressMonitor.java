package jash.generation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import jash.helpers.JashThreading;

public class ProgressMonitor implements Callable<Object> {
	
	private static AtomicInteger progress = new AtomicInteger(0);
	private static AtomicInteger total = new AtomicInteger(0);
	
	private static AtomicBoolean isRunning = new AtomicBoolean(false);
	private static AtomicBoolean isDone = new AtomicBoolean(false);
	
	private static List<IBProgressMonitor> listeners = new ArrayList<>();
	
	public static synchronized void reset() {
		
		if (isRunning.get() == true)
			isDone.set(true);
		
		BThread.sleepSeconds(3);
		
		isDone.set(false);
		progress.set(0);
		total.set(0);
	}
	
	public static void addListener(IBProgressMonitor l) {
		listeners.add(l);
	}
	
	public static Boolean isDone() {
		
		return isDone.get();
	}
	
	public Object call() {
		
		while (isDone.get() == false) {
			
			if (progress.get() == total.get()) {
				
				BThread.sleepSeconds(2);
				if (progress.get() == total.get()) {
					isDone.set(true);
				}
			}
			
			for (IBProgressMonitor l : listeners)
				l.progressed(progress.get(), total.get());
		}
	
		isRunning.set(false);
		return null;
	}
	
	private static void runIfStopped() {
		
		if (isRunning.get() == true)
			return;
			
		isDone.set(false);
		isRunning.set(true);
		
		ProgressMonitor progMon = new ProgressMonitor();
		JashThreading.execService.submit(progMon);
		
	}
	
	public static void incrementProgress(Integer addtnl) {
		
		progress.addAndGet(addtnl);
		runIfStopped();
	}
	
	public static void incrementTotal(Integer addtnl) {
		
		total.addAndGet(addtnl);
		runIfStopped();
	}
	
	public static Integer getProgress() {
		
		return progress.get();
	}
	
	public static Integer getTotal() {
		
		return total.get();
	}
}

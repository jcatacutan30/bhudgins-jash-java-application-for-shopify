package jash.helpers;

import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JashThreading {

	public static final CompletionService<Object> service = new ExecutorCompletionService<Object>(Executors.newCachedThreadPool());
	public static final ExecutorService execService = Executors.newCachedThreadPool(); 
}

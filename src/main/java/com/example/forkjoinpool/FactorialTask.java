package com.example.forkjoinpool;

import java.math.BigInteger;
import java.util.concurrent.RecursiveTask;

public class FactorialTask extends RecursiveTask<BigInteger> {
    private static final int THRESHOLD = 5;

    private final int start;
    private final int end;
    public FactorialTask(int n){
        this(1,n);
    }
    private FactorialTask(int start,int end){
        this.start = start;
        this.end = end;
    }
    @Override
    protected BigInteger compute() {
        int lenght = end - start+1;
        if(lenght<=THRESHOLD){
            return computeSequentially();
        }
        int middle =  start+(end-start)/2;

        FactorialTask leftTask = new FactorialTask(start,middle);
        FactorialTask rightTask = new FactorialTask(middle+1,end);

        leftTask.fork();
        BigInteger rightResult  = rightTask.compute();
        BigInteger leftResult  = leftTask.join();

        return leftResult.multiply(rightResult);
    }

    private BigInteger computeSequentially() {
        BigInteger result = BigInteger.ONE;
        for (int i = start;i<=end;i++){
            result=result.multiply(BigInteger.valueOf(i));
        }
        return result;
    }
}

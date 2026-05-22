package ch.unisg.pitas.worker;

import org.springframework.stereotype.Service;

@Service
public class Worker {

    public int addNumbers(int a, int b) {
        return a + b;
    }
}
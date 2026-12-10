package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.concurrent.Executors;

public class Controller {
    private final IRepository repo;
    private boolean displayFlag;
    private ExecutorService executor;

    public Controller(IRepository repo) {
        this.repo = repo;
        this.displayFlag = false;
    }

    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);

        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());

            while (!prgList.isEmpty()) {
                collectGarbage(prgList);
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getPrgList());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private void display(PrgState state) {
        if (displayFlag) {
            System.out.println(state);
        }
    }

    public void setDisplayFlag(boolean displayFlag) {
        this.displayFlag = displayFlag;
    }

    private List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    private void oneStepForAllPrg(List<PrgState> prgList)
            throws MyException, InterruptedException {

        for (PrgState prg : prgList)
            repo.logPrgStateExec(prg);

        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                .toList();

        List<PrgState> newPrgList = new ArrayList<>();

        for (Future<Optional<PrgState>> future : executor.invokeAll(callList)) {
            try {
                future.get().ifPresent(newPrgList::add);
            } catch (ExecutionException e) {
                if (e.getCause() instanceof MyException me)
                    throw me;

                throw new MyException("unexpected error: " + e.getCause());
            }
        }

        prgList.addAll(newPrgList);

        for (PrgState prg : prgList)
            repo.logPrgStateExec(prg);

        repo.setPrgList(prgList);
    }
}
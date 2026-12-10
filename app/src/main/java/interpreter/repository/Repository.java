
package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {
    private List<PrgState> prgList;
    private final String logFilePath;

    public Repository(PrgState initialPrg, String logFilePath) {
        this.prgList = new ArrayList<>();
        this.prgList.add(initialPrg);
        this.logFilePath = logFilePath;
    }

    @Override
    public List<PrgState> getPrgList() {
        return new ArrayList<>(prgList);
    }

    @Override
    public void setPrgList(List<PrgState> prgList) {
        this.prgList = new ArrayList<>(prgList);
    }

    @Override
    public void logPrgStateExec(PrgState state) throws MyException {
        try (BufferedWriter writer = Files.newBufferedWriter(
                Path.of(logFilePath),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            writer.write(state.toLogString());
            writer.newLine();

        } catch (IOException e) {
            throw new RepositoryException(
                    "Error writing to log file: " + e.getMessage()
            );
        }
    }
}

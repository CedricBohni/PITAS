package ch.unisg.pitas.workerpool;

import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.workerpool.adapter.out.web.WorkerAddedEventWebAdapter;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;


@SpringBootTest
class WorkerPoolApplicationTests {


    @MockBean
    private WorkerAddedEventWebAdapter workerAddedEventWebAdapter;

	@Test
	void contextLoads() {
        Mockito.doNothing().when(workerAddedEventWebAdapter).workerAdded(Mockito.any());

	}

}

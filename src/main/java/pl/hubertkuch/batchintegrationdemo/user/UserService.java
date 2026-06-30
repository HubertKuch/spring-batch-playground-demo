package pl.hubertkuch.batchintegrationdemo.user;

import org.jooq.DSLContext;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.stereotype.Service;
import pl.hubertkuch.batchintegrationdemo.jooq.tables.records.CustomerRecord;

import java.util.List;
import java.util.Optional;

import static pl.hubertkuch.batchintegrationdemo.jooq.Tables.CUSTOMER;

@Service
public class UserService {

    private final DSLContext dsl;

    public UserService(DSLContext dsl) {
        this.dsl = dsl;
    }

    public Optional<CustomerRecord> fetchById(Integer id) {
        var query = dsl.selectFrom(CUSTOMER)
                .where(CUSTOMER.ID.eq(id));
        return query.fetchOptional();
    }

    public int countAll() {
        return dsl.fetchCount(CUSTOMER);
    }

    public void saveBatch(Chunk<? extends CustomerRecord> customers) {
        var items = (List<CustomerRecord>) customers.getItems();
        var batch = dsl.batchInsert(items);
        batch.execute();
    }
}

package ro.utcn.ems.monitoring;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
@Component
@DependsOnDatabaseInitialization
public class MonitoringSchemaMigration {
    private final JdbcTemplate jdbc;
    public MonitoringSchemaMigration(JdbcTemplate jdbc){this.jdbc=jdbc;}
    @PostConstruct public void migrate(){
        Integer count=jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='synchronized_devices' AND column_name='max_consumption'",Integer.class);
        if(count!=null && count==0){
            try{jdbc.execute("ALTER TABLE synchronized_devices ADD COLUMN max_consumption DECIMAL(12,2) NULL");}
            catch(org.springframework.dao.DataAccessException e){
                // A concurrent replica may have applied the same migration.
                Integer updated=jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='synchronized_devices' AND column_name='max_consumption'",Integer.class);
                if(updated==null || updated==0) throw e;
            }
        }
    }
}

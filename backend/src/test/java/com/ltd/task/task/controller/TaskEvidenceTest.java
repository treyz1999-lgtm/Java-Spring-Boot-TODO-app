package com.ltd.task.task.controller;

import com.ltd.task.task.domain.*;
import com.ltd.task.task.repository.TaskRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.ObjectMapper;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:todo_evidence;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.properties.hibernate.generate_statistics=true", "logging.level.org.hibernate.stat=OFF", "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=OFF"})
@AutoConfigureMockMvc
class TaskEvidenceTest {
    @Autowired MockMvc mvc;
    @Autowired TaskRepository repository;
    @Autowired EntityManagerFactory factory;
    final ObjectMapper mapper=new ObjectMapper();
    static final String PATH="/api/v1/tasks";
    static final String CREATE="{\"title\":\"Evidence\",\"description\":\"Fictional\",\"dueDate\":\"2026-12-15\",\"priority\":\"HIGH\"}";
    @BeforeEach void clear(){repository.deleteAll();}
    MvcResult create()throws Exception{return mvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content(CREATE)).andExpect(status().isCreated()).andReturn();}
    UUID id(MvcResult r)throws Exception{return UUID.fromString(mapper.readTree(r.getResponse().getContentAsString()).path("id").asText());}
    String update(String title){return "{\"title\":\""+title+"\",\"description\":null,\"dueDate\":\"2026-12-16\",\"status\":\"COMPLETE\",\"priority\":\"LOW\"}";}

    @Test void persistedIdentityTimestampsDateAndChangedUpdate()throws Exception{
        UUID id=id(create());var before=repository.findById(id).orElseThrow();
        assertEquals(TaskStatus.OPEN,before.getStatus());assertNotNull(before.getCreated());assertNotNull(before.getUpdated());
        assertEquals(LocalDate.of(2026,12,15),before.getDueDate());
        mvc.perform(put(PATH+"/"+id).contentType(MediaType.APPLICATION_JSON).content(update("Changed"))).andExpect(status().isOk());
        var after=repository.findById(id).orElseThrow();assertEquals(before.getCreated(),after.getCreated());
        assertTrue(after.getUpdated().isAfter(before.getUpdated()));assertEquals("Changed",after.getTitle());
        assertNull(after.getDescription());assertEquals(TaskStatus.COMPLETE,after.getStatus());assertEquals(TaskPriority.LOW,after.getPriority());
        assertEquals(LocalDate.of(2026,12,16),after.getDueDate());
    }
    @Test void noOpUpdateDoesNotChangePersistedTimestamp()throws Exception{
        UUID id=id(create());mvc.perform(put(PATH+"/"+id).contentType(MediaType.APPLICATION_JSON).content(update("Same"))).andExpect(status().isOk());
        var before=repository.findById(id).orElseThrow();
        mvc.perform(put(PATH+"/"+id).contentType(MediaType.APPLICATION_JSON).content(update("Same"))).andExpect(status().isOk());
        assertEquals(before.getUpdated(),repository.findById(id).orElseThrow().getUpdated());
    }
    @Test void requiredCreateFieldsRejectWithoutPersistence()throws Exception{
        for(String body:List.of("{}","{\"title\":\" \",\"dueDate\":\"2026-12-15\",\"priority\":\"LOW\"}","{\"title\":\"Fixture\",\"priority\":\"LOW\"}","{\"title\":\"Fixture\",\"dueDate\":\"2026-12-15\"}")){
            mvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Request validation failed")).andExpect(jsonPath("$.fieldErrors").isMap());
            assertEquals(0,repository.count());
        }
    }
    @Test void malformedDateEnumAndJsonRejectWithoutPersistence()throws Exception{
        for(String body:List.of(CREATE.replace("2026-12-15","bad-date"),CREATE.replace("HIGH","UNKNOWN"),"not-json")){
            mvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Malformed request body"));
            assertEquals(0,repository.count());
        }
    }
    @Test void fullUpdateRequiresFieldsAndDoesNotPartiallyMutate()throws Exception{
        UUID id=id(create());var before=repository.findById(id).orElseThrow();
        mvc.perform(put(PATH+"/"+id).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Attempt\"}")).andExpect(status().isBadRequest());
        var after=repository.findById(id).orElseThrow();assertEquals(before.getTitle(),after.getTitle());assertEquals(before.getUpdated(),after.getUpdated());
    }
    @Test void missingIdsInvalidUuidAndRepeatedDelete()throws Exception{
        UUID missing=UUID.randomUUID();
        mvc.perform(put(PATH+"/"+missing).contentType(MediaType.APPLICATION_JSON).content(update("Fixture"))).andExpect(status().isNotFound());
        mvc.perform(delete(PATH+"/"+missing)).andExpect(status().isNotFound());
        mvc.perform(delete(PATH+"/not-a-uuid")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Invalid value for taskId"));
        UUID existing=id(create());mvc.perform(delete(PATH+"/"+existing)).andExpect(status().isNoContent());
        assertFalse(repository.existsById(existing));mvc.perform(delete(PATH+"/"+existing)).andExpect(status().isNotFound());
    }
    @Test void collectCrudTimingsAndSqlCounts()throws Exception{
        for(int i=0;i<25;i++)repository.saveAndFlush(new Task("Seed "+i,null,LocalDate.of(2026,12,15),TaskPriority.LOW));
        var stats=factory.unwrap(SessionFactory.class).getStatistics();
        var rows=new ArrayList<Map<String,Object>>();var summaries=new LinkedHashMap<String,Object>();
        UUID updateId=repository.findAll().getFirst().getId();
        for(String op:List.of("create","list","update","delete")){
            var deleteIds=new ArrayList<UUID>();
            if(op.equals("delete"))for(int i=0;i<55;i++)deleteIds.add(repository.saveAndFlush(new Task("Delete fixture "+i,null,LocalDate.of(2026,12,15),TaskPriority.LOW)).getId());
            long startCount=repository.count();var times=new ArrayList<Double>();var sql=new ArrayList<Long>();
            for(int i=-5;i<50;i++){
                MockHttpServletRequestBuilder request=switch(op){
                    case "create"->post(PATH).contentType(MediaType.APPLICATION_JSON).content(CREATE);
                    case "list"->get(PATH);
                    case "update"->put(PATH+"/"+updateId).contentType(MediaType.APPLICATION_JSON).content(update("Timing "+i));
                    default->delete(PATH+"/"+deleteIds.get(i+5));};
                long beforeSql=stats.getPrepareStatementCount();long start=System.nanoTime();
                var result=mvc.perform(request).andReturn();double ms=(System.nanoTime()-start)/1e6;long commands=stats.getPrepareStatementCount()-beforeSql;
                int expected=op.equals("create")?201:op.equals("delete")?204:200;assertEquals(expected,result.getResponse().getStatus());
                if(op.equals("create")){UUID newId=id(result);assertTrue(repository.existsById(newId));}
                if(op.equals("list"))assertEquals(startCount,mapper.readTree(result.getResponse().getContentAsString()).size());
                if(op.equals("update"))assertEquals("Timing "+i,repository.findById(updateId).orElseThrow().getTitle());
                if(op.equals("delete"))assertFalse(repository.existsById(deleteIds.get(i+5)));
                if(i>=0){times.add(ms);sql.add(commands);rows.add(Map.of("operation",op,"milliseconds",ms,"status",expected,"preparedSqlStatements",commands));}
            }
            var sorted=times.stream().sorted().toList();summaries.put(op,Map.of("samples",50,"warmups",5,"startingTasksBeforeWarmup",startCount,"endingTasks",repository.count(),"medianMs",(sorted.get(24)+sorted.get(25))/2,"p95Ms",sorted.get(47),"preparedStatementSamples",sql));
        }
        var report=new LinkedHashMap<String,Object>();report.put("schemaVersion",1);report.put("utc",Instant.now().toString());
        report.put("baseRevision",git("rev-parse","HEAD"));report.put("dirty",!git("status","--porcelain").isBlank());report.put("java",System.getProperty("java.version"));report.put("os",System.getProperty("os.name")+" "+System.getProperty("os.version"));report.put("processors",Runtime.getRuntime().availableProcessors());
        report.put("layer","full Spring application context, MockMvc + isolated in-memory H2/JPA; not network HTTP/browser");report.put("timings",summaries);report.put("samples",rows);
        report.put("sqlDefinition","Hibernate prepared statement counter delta around each MVC request; excludes later independent repository assertions, fixture setup and transaction controls; not network round trips.");
        report.put("limitations",List.of("Fictional small in-memory dataset, one local run; no deployed throughput or before/after improvement.","Create/delete workloads change row counts; list fixture is fixed at 80 tasks. Raw starting/ending counts retained.","Five warmups per operation then fifty measured operations; context startup and fixture setup excluded.","SQL statistics enabled can add overhead; MockMvc serialization included, response parsing and repository verification excluded.","Browser timezone/forms/refresh/repeated-click behavior not exercised."));
        Path output=Path.of("measurement-results/todo-baseline-01.json");Files.createDirectories(output.getParent());mapper.writerWithDefaultPrettyPrinter().writeValue(output.toFile(),report);
    }
    static String git(String... args)throws Exception{var command=new ArrayList<String>();command.add("git");command.addAll(List.of(args));var p=new ProcessBuilder(command).start();String value=new String(p.getInputStream().readAllBytes()).trim();if(p.waitFor()!=0)throw new IllegalStateException("git failed");return value;}
}

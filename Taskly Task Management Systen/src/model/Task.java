package model;

public class Task {

    private int taskId;
    public String title;
    private String description;
    private String status; // pending, completed, overdue
    private boolean isCompleted = false;
    private String deadline;
    private String startDate;
    private String dateCreated;


    //for loading tasks from a file
    public Task(String title, String description, String dateCreated,
                String deadline, String status, boolean isCompleted) {

        this.description = description;
        this.title = title;
        this.dateCreated = dateCreated;
        this.isCompleted = isCompleted;
        this.deadline = deadline;
        this.status = status;
    }
    public Task() {}

    //task ID
    public int getTaskId() {return taskId;}
    public void setTaskId(int taskId) {this.taskId = taskId;}

    //task title
    public String getTitle() {return title;}
    public void setTitle(String title) {this.title = title;}

    //task description
    public String getDescription() {return description;}
    public void setDescription(){this.description = description;}

    //status
    public String getStatus() {return status;}
    public void setStatus(String status) {this.status = status;}

    //task deadline
    public String getDeadline() {return deadline;}
    public void setDeadline(String deadline) {this.deadline = deadline;}

    //date created
    public String getDateCreated() {return dateCreated;}
    public void setDateCreated(String dateCreated) {this.dateCreated = dateCreated;}

    //start date
    public String getStartDate(){return startDate;}
    public void setStartDate(String startDate){}

    public String isComplete() {
        if(markAsCompleted()){
            return "Task Completed";
        }else{
            return "Task Incomplete";
        }
    }
    public boolean markAsCompleted() {
        return isCompleted;
    }
    public boolean markAsIncomplete() {return isCompleted;}


}

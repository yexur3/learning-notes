package org.cloudsimplus.examples;


public class SettingOfSimulation {

    public static final String FILE_PATH ="C:\\Users\\ilias\\Documents\\learning_programing\\learning-notes\\java-projects\\university_homework_os\\src\\main\\java\\org\\cloudsimplus\\examples\\";
    public static int NUM_OF_INITIAL_CLOUDLETS = 50;
    public static int NUM_OF_CLOUDLETS = 4500;     // počet úloh (cloudletov);
    public static int LOAD_SIZE = 50;
    public static double ARRIVAL_TIME = 0.5;
    public static int NUM_OF_VMS = 40;// počet VM (viruálnych strojov);
    public static String NAME_OF_CSV_FILE = FILE_PATH + "Results_of_CloudSimPlusSimulation.csv";
    public static String SCHEDULING_ALGORITHM = "FCFS_algorithm";

    //súčet obidvoch častí musí byť presne 100
    public static int PART_OF_SHORT_IOT_TASKS = 50; // percentuálny podiel krátkych IoT úloh v datasete
    public static int PART_OF_LONG_IOT_TASKS = 50; // percentuálny podiel dlhých IoT úloh v datasete




// urobime porovnanie EDF vs EDF improved so 40 VMS a 250 az 5000 ulohami na troch datasetoch, datasety zvacujememe po 250

//    public static String CLOUDLET_SCHEDULING_METHOD = "SpaceShared";
//    public static final String VM_SCHEDULING_METHOD = "SpaceShared";


//    public static CloudletScheduler setCloudletSchedulingMethod(){
//        if (CLOUDLET_SCHEDULING_METHOD == "TimeShared"){
//            return new CloudletSchedulerTimeShared();
//        } else {
//            return new CloudletSchedulerSpaceShared();
//        }
//
//    }

//    public static VmScheduler setVMSchedulingMethod(List<? extends Pe> pelist){
//        if (VM_SCHEDULING_METHOD == "TimeShared"){
//            return new VmSchedulerTimeShared(pelist);
//        } else {
//            return new VmSchedulerSpaceShared(pelist);
//        }
//    }

    public static void setNumOfCloudlets(int count) {
        NUM_OF_CLOUDLETS = count;
    }

    public static int getNumOfCloudlets() {return NUM_OF_CLOUDLETS; }

    public static void setNumOfVMs(int count) {
        NUM_OF_VMS = count;
    }

//    public static void changeCloudletSchedulingMethod(){
//        if (CLOUDLET_SCHEDULING_METHOD == "TimeShared"){
//            CLOUDLET_SCHEDULING_METHOD = "SpaceShared";
//        } else {
//            CLOUDLET_SCHEDULING_METHOD = "TimeShared";
//        }
//    }


}
/*
 * CloudSim Plus: A modern, highly-extensible and easier-to-use Framework for
 * Modeling and Simulation of Cloud Computing Infrastructures and Services.
 * http://cloudsimplus.org
 *
 *     Copyright (C) 2015-2021 Universidade da Beira Interior (UBI, Portugal) and
 *     the Instituto Federal de Educação Ciência e Tecnologia do Tocantins (IFTO, Brazil).
 *
 *     This file is part of CloudSim Plus.
 *
 *     CloudSim Plus is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     CloudSim Plus is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with CloudSim Plus. If not, see <http://www.gnu.org/licenses/>.
 */
package org.cloudsimplus.examples;

import org.apache.commons.math3.util.Precision;
import org.cloudsimplus.brokers.DatacenterBroker;
import org.cloudsimplus.brokers.DatacenterBrokerSimple;
import org.cloudsimplus.cloudlets.Cloudlet;
import org.cloudsimplus.core.CloudSimPlus;
import org.cloudsimplus.core.Simulation;
import org.cloudsimplus.datacenters.Datacenter;
import org.cloudsimplus.datacenters.DatacenterSimple;
import org.cloudsimplus.distributions.ContinuousDistribution;
import org.cloudsimplus.distributions.PoissonDistr;
import org.cloudsimplus.distributions.UniformDistr;
import org.cloudsimplus.hosts.Host;
import org.cloudsimplus.hosts.HostSimple;
import org.cloudsimplus.listeners.EventInfo;
import org.cloudsimplus.listeners.EventListener;
import org.cloudsimplus.listeners.VmHostEventInfo;
import org.cloudsimplus.provisioners.ResourceProvisionerSimple;
import org.cloudsimplus.resources.Pe;
import org.cloudsimplus.resources.PeSimple;
import org.cloudsimplus.schedulers.cloudlet.CloudletSchedulerSpaceShared;
import org.cloudsimplus.schedulers.vm.VmSchedulerSpaceShared;
import org.cloudsimplus.utilizationmodels.UtilizationModelDynamic;
import org.cloudsimplus.utilizationmodels.UtilizationModelFull;
import org.cloudsimplus.vms.Vm;
import org.cloudsimplus.vms.VmSimple;

import java.io.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Shows how to keep the simulation running, even
 * when there is no event to be processed anymore.
 * It calls the {@link Simulation#terminateAt(double)} to define
 * the time the simulation must be terminated.
 *
 * <p>The example is useful when you want to run a simulation
 * for a specific amount of time, for instance, to wait random arrival
 * or requests (such as Cloudlets and VMs).
 * Lets say you want to run a simulation for 24 hours.
 * This way, you just need to call {@code simulation.terminateAt(60*60*24)} (realize the value is in seconds).</p>
 *
 * <p>It creates Cloudlets randomly, according to a pseudo random number generator (PRNG) following the
 * {@link UniformDistr uniform distribution}. You can change the PRNG as you wish,
 * for instance, to use a {@link PoissonDistr} arrival process.</p>
 *
 * <p>The example uses the CloudSim Plus {@link EventListener} feature
 * to enable monitoring the simulation and dynamically creating Cloudlets and VMs at runtime.
 * It relies on
 * <a href="https://docs.oracle.com/javase/tutorial/java/javaOO/methodreferences.html">Java 8 Method References</a>
 * to set a method to be called for {@link Simulation#addOnClockTickListener(EventListener) onClockTick events}.
 * It enables getting notifications when the simulation clock advances, then creating and submitting new cloudlets.
 * </p>
 *
 * <p>Since the simulation was set to keep waiting for new events
 * until a defined time, the clock will be updated
 * even if no event arrives, to simulate time passing.
 * Check the {@link Simulation#terminateAt(double)} for details.
 * The simulation will just end at the specified time.
 * </p>
 *
 * @author Manoel Campos da Silva Filho
 * @since CloudSim Plus 4.0.4
 *
 */
public class CloudSimPlusOwnAlgorithm {
    /**
     * @see Simulation#terminateAt(double)
     */
//    private static final double TIME_TO_TERMINATE_SIMULATION = 30;

    /**
     * @see Datacenter#getSchedulingInterval()
     */
    private static final int SCHEDULING_INTERVAL = 1;

    private static final int HOSTS = 100;
    private static final int HOST_PES = 8;

    private static final int VMS = SettingOfSimulation.NUM_OF_VMS;
    private static final int VM_PES = 1;

    private static final int CLOUDLET_PES = 1;
//    private static final int CLOUDLET_LENGTH = 10000;
    private static double arrivalTime = SettingOfSimulation.ARRIVAL_TIME;
    private static int allVmCount = 0;
    /**
     * Number of Cloudlets to be statically created when the simulation starts.
     */
    private static  int INITIAL_CLOUDLETS_NUMBER = SettingOfSimulation.NUM_OF_INITIAL_CLOUDLETS;
    private static  int NUMBER_OF_CLOUDLETS = SettingOfSimulation.NUM_OF_CLOUDLETS; //VM_PES_NUMBER;
    private static  int LOAD_SIZE = SettingOfSimulation.LOAD_SIZE;
    private static int num_of_tasks = -1;
    private final List<Cloudlet_IoT> cloudletList;
//    public static ArrayList<Integer> dataset_task_lengths;
//    public static ArrayList<Double> deadline_for_IoT_tasks;
    public static ArrayList<Long> lengths_for_IoT_type_1;
    public static ArrayList<Long> lengths_for_IoT_type_2;
    public static ArrayList<Double> deadlines_for_IoT_type_1;
    public static ArrayList<Double> deadlines_for_IoT_type_2;
    public static int num_of_short_IoT_tasks = 0;
    public static int num_of_long_IoT_tasks = 0;
    public static int count_tasks_1 = 0;
    public static int count_tasks_2 = 0;
    public static long length_tasks_1 = 0;
    public static long length_tasks_2 = 0;
    public static int count_vm_0 = 0;
    public static int count_vm_1 = 0;
    public static int count_vm_2 = 0;
    public static int count_vm_3 = 0;
    public static long all_vm_mips = 0;
    public static long all_tasks_count = 0;
    public static double task_deadline = 0.0;
    public static long task_length = 0;
    public static long task_fileSize = 0;
    public static long task_outputSize = 0;
    public static List<Cloudlet_IoT> assignedCloudletList = new ArrayList<>(INITIAL_CLOUDLETS_NUMBER);
    public static List<Double> loadOnVmList = new ArrayList<>();
    public static Double percentage_of_successful_IoT_tasks = 0.0;
    public static double successful_IoT_tasks = 0;
    public static double failed_IoT_tasks = 0;
    public static double percentage_of_failed_tasks = 0.0;
    public static double simulation_time = 0.0;
    public static int numOfcompletedTaskprevious = 0;
    public static int numOfCompletedTask = 0;
    public static long sumTasksLengths = 0;
    public static List<Cloudlet_IoT> finished_cloudlet_list = new ArrayList<>();

    private final CloudSimPlus simulation;
    private final DatacenterBroker broker0;
    private final List<Vm> vmList;
    int createVmsNumber = 0;
    static Boolean condition1 = false;
    static Boolean condition2 = false;
    static Boolean condition3 = false;
    static int limitValue = 250;  //400
    public static double diffMakespan = 0.0;
    public static double diffMakespanPrev = 0.0;
    public static double previousMaxBussyTime = 0.0;
    public static double maxBussyTime = -2.0;

    private final Datacenter datacenter0;
    private final ContinuousDistribution random;

    public static void main(String[] args) throws IOException {
        if (SettingOfSimulation.PART_OF_SHORT_IOT_TASKS + SettingOfSimulation.PART_OF_LONG_IOT_TASKS != 100.00) {
            System.out.println("Percento uloh z datasetov sa nerovna 100 !!!!!!!");
            System.exit(1);
        } else {
            new CloudSimPlusOwnAlgorithm();
        }
    }



    private CloudSimPlusOwnAlgorithm() throws IOException {
        /*Enables just some level of log messages.
          Make sure to import org.cloudsimplus.util.Log;*/
        //Log.setLevel(ch.qos.logback.classic.Level.WARN);

        simulation = new CloudSimPlus();
        random = new UniformDistr();
//        simulation.terminateAt(TIME_TO_TERMINATE_SIMULATION);
        datacenter0 = createDatacenter();

        broker0 = new DatacenterBrokerSimple(simulation);


        //nacitanie dlzok uloh zo suborov txt o datasetoch
        lengths_for_IoT_type_1 = readDatasetFromFile(SettingOfSimulation.FILE_PATH + "Dataset_type_4.txt");
        lengths_for_IoT_type_2 = readDatasetFromFile(SettingOfSimulation.FILE_PATH + "Dataset_type_5.txt");

        //nacitanie deadlines uloh zo suborov txt o datasetoch
        deadlines_for_IoT_type_1 = readDeadlineFromFile(SettingOfSimulation.FILE_PATH + "Deadline_for_dataset_4.txt");
        deadlines_for_IoT_type_2 = readDeadlineFromFile(SettingOfSimulation.FILE_PATH + "Deadline_for_dataset_5.txt");

        vmList = createVms();
        for (int i = 0; i < vmList.size(); i++) {
            loadOnVmList.add(0.0);
//            numOfTaskOnVmList.add(0);
        }


        cloudletList = createCloudlets(INITIAL_CLOUDLETS_NUMBER);
        for (Cloudlet_IoT cloudlet : cloudletList) {
            System.out.println("Deadline: " + cloudlet.getDeadline() +" "+ cloudlet.getArrivalTime());
        }


//      odoslanie zoznamu s výpočtovými zdrojmi a zavolanie rozvrhovacieho algoritmu,ktorý priradí úlohy na spracovanie
        broker0.submitVmList(vmList);
        runSchedulingAlgorithm((DatacenterBrokerSimple) broker0,cloudletList,vmList, 0.0);

//      funkcia (listener) ktorá zisťuje, aký je aktuálny čas v systéme
        simulation.addOnClockTickListener(this::createNewGroupOfCloudlets);

        simulation.start();

        final var cloudletFinishedList = broker0.getCloudletFinishedList();


        final int dynamicCreatedCloudlets = num_of_tasks +1  - INITIAL_CLOUDLETS_NUMBER;
        System.out.println(
                    "Number of Arrived Cloudlets: " +
                            cloudletList.size() + " (" + INITIAL_CLOUDLETS_NUMBER + " statically created and " +
                            dynamicCreatedCloudlets + " created during simulation runtime)");


        printCloudletList(cloudletFinishedList);



        all_tasks_count = count_tasks_1 + count_tasks_2;
        percentage_of_successful_IoT_tasks = (successful_IoT_tasks / all_tasks_count * 100);
        percentage_of_successful_IoT_tasks = Precision.round(percentage_of_successful_IoT_tasks, 4);
        allVmCount = vmList.size();
        sumTasksLengths = length_tasks_1 + length_tasks_2;


//        počet úspešne a neúspešne priradených úloh a vypocet percenta neuspesne priradenych uloh
        failed_IoT_tasks = all_tasks_count - successful_IoT_tasks;
        percentage_of_failed_tasks = (failed_IoT_tasks / (all_tasks_count)) * 100;
        percentage_of_failed_tasks = Precision.round(percentage_of_failed_tasks, 4);

        //zapis vysledkov simulacie do csv suboru
        zapisDataDoCSVSuboru(vytvorPoleStringov());

        System.out.println("");
        System.out.println("Pocet kratkych IoT uloh je "+ count_tasks_1 +" a ich dĺžka je " + length_tasks_1 + " MI");
        System.out.println("Pocet dlhych IoT uloh je "+ count_tasks_2 + " a ich dĺžka je " + length_tasks_2 + " MI");
        System.out.println("Úlohy majú celkovú dĺžku " + sumTasksLengths + " MI");
        System.out.println("Toto je pocet strojov "+ allVmCount);
        System.out.println("Čas dokončenia poslednej úlohy je "+ simulation_time);
        System.out.println("Počet úspešne priradených IoT úloh je "+ successful_IoT_tasks);
        System.out.println("Počet neúspešne priradených IoT úloh je "+ failed_IoT_tasks);
        System.out.println("Percento úspešne priradených IoT úloh je " + percentage_of_successful_IoT_tasks + " %");

        restore_static_variables();


    }

    /**
     * Creates a Datacenter and its Hosts.
     */
    private Datacenter createDatacenter() {
        final var hostList = new ArrayList<Host>(HOSTS);
        for(int i = 0; i < HOSTS; i++) {
            Host host;
            if (i % 4 == 0){
                host = createHost(1000);
            }else if (i % 4 == 1){
                host = createHost(2000);
            } else if (i % 4 == 2) {
                host = createHost(3000);
            } else {
                host = createHost(4000);
            }
            hostList.add(host);

        }

        final var dc = new DatacenterSimple(simulation, hostList);
        dc.setSchedulingInterval(SCHEDULING_INTERVAL);
        return dc;
    }

    private Host createHost(int mips) {
        final var peList = new ArrayList<Pe>(HOST_PES);
        //List of Host's CPUs (Processing Elements, PEs)
        for (int i = 0; i < HOST_PES; i++) {
            peList.add(new PeSimple(mips));
        }

        final long ram = 2048; //in Megabytes
        final long bw = 10000; //in Megabits/s
        final long storage = 1000000; //in Megabytes
        final var host = new HostSimple(ram, bw, storage, peList)
                .setStateHistoryEnabled(true)
                .setRamProvisioner(new ResourceProvisionerSimple())
                .setBwProvisioner(new ResourceProvisionerSimple())
                .setVmScheduler(new VmSchedulerSpaceShared());
        return host;
    }

    /**
     * Creates a list of VMs.
     */
    private List<Vm> createVms() {
        final var newVmList = new ArrayList<Vm>(VMS);
        for (int i = 0; i < VMS; i++) {
            if (i % 4 == 0) {
                newVmList.add(createVm(VM_PES, 1000));
                count_vm_0++;
                all_vm_mips = all_vm_mips + 1000;
            } else if (i % 4 == 1) {
                newVmList.add(createVm(VM_PES, 2000));
                count_vm_1++;
                all_vm_mips = all_vm_mips + 2000;
            } else if (i % 4 == 2) {
                newVmList.add(createVm(VM_PES, 3000));
                count_vm_2++;
                all_vm_mips = all_vm_mips + 3000;
            }
            else {
                newVmList.add(createVm(VM_PES, 4000));
                count_vm_3++;
                all_vm_mips = all_vm_mips + 4000;
            }

        }
        for (int i = 0; i < newVmList.size(); i++) {
            newVmList.get(i).enableUtilizationStats();
        }
        return newVmList;
    }

    private Vm createVm(final int pes, int mips) {
        return new VmSimple(createVmsNumber++, mips, pes)
            .setRam(1000).setBw(1000).setSize(10000)
            .setCloudletScheduler(new CloudletSchedulerSpaceShared());

    }

    /**
     * Creates a list of Cloudlets.
     * @param num_of_initial_tasks is number of Cloudlets to create statically
     */
    private List<Cloudlet_IoT> createCloudlets(final int num_of_initial_tasks) {
        final var newCloudletList = new ArrayList<Cloudlet_IoT>(num_of_initial_tasks);
        num_of_short_IoT_tasks = (int) Math.floor(SettingOfSimulation.NUM_OF_INITIAL_CLOUDLETS * ((double) SettingOfSimulation.PART_OF_SHORT_IOT_TASKS / 100));
        num_of_long_IoT_tasks = (int) Math.ceil(SettingOfSimulation.NUM_OF_INITIAL_CLOUDLETS * ((double) SettingOfSimulation.PART_OF_LONG_IOT_TASKS / 100));
        int count = 0;
        while (count < num_of_initial_tasks) {
            final var cloudlet = createCloudlet();

            // volanie funkcie ktorá načíta parametre všetkých úloh
            getParametersOfTask();

            cloudlet.setLength(task_length);
            cloudlet.setDeadline(task_deadline);
            cloudlet.setFileSize(task_fileSize);
            cloudlet.setOutputSize(task_outputSize);
            newCloudletList.add(cloudlet);
            count++;
        }

        return newCloudletList;
    }

//    funkcia ktorá načíta parametre všetkých úloh
    void getParametersOfTask() {

        if (num_of_short_IoT_tasks != 0 && num_of_long_IoT_tasks != 0){
            if (num_of_tasks % 2 == 0){
                task_length = lengths_for_IoT_type_1.get(num_of_tasks);
                task_deadline = deadlines_for_IoT_type_1.get(num_of_tasks);
                task_fileSize = ThreadLocalRandom.current().nextLong(10, 20 + 1);
                task_outputSize = ThreadLocalRandom.current().nextLong(10, 20 + 1);
//                            sum_tasks_lengths_1 = sum_tasks_lengths_1 + task_length;
                count_tasks_1 = count_tasks_1 + 1;
                length_tasks_1 = length_tasks_1 + task_length;
                num_of_short_IoT_tasks--;
                System.out.println("Toto su parametre ulohy IoT ulohy typu 1 " + num_of_tasks);
                System.out.println("Task Length = " + task_length);
                System.out.println("Deadline = " + task_deadline);
                System.out.println("Task FileSize = " + task_fileSize);
                System.out.println("Task OutputSize = " + task_outputSize);
//                            System.out.println("Pocet vyzadovanych jadier je = " + pesNumber);
                System.out.println(" ");

            } else if (num_of_tasks % 2 == 1){
                task_length = lengths_for_IoT_type_2.get(num_of_tasks);
                task_deadline = deadlines_for_IoT_type_2.get(num_of_tasks);
                task_fileSize = ThreadLocalRandom.current().nextLong(10, 20 + 1);
                task_outputSize = ThreadLocalRandom.current().nextLong(10, 20 + 1);
//                            sum_tasks_lengths_2 = sum_tasks_lengths_2 + task_length;
                count_tasks_2 = count_tasks_2 + 1;
                length_tasks_2 = length_tasks_2 + task_length;
                num_of_long_IoT_tasks--;
                System.out.println("Toto su parametre ulohy IoT ulohy typu 2 " + num_of_tasks);
                System.out.println("Task Length = " + task_length);
                System.out.println("Deadline = " + task_deadline);
                System.out.println("Task FileSize = " + task_fileSize);
                System.out.println("Task OutputSize = " + task_outputSize);
//                            System.out.println("Pocet vyzadovanych jadier je = " + pesNumber);
                System.out.println(" ");
            }
        } else if (num_of_short_IoT_tasks == 0) {
            task_length = lengths_for_IoT_type_2.get(num_of_tasks);
            task_deadline = deadlines_for_IoT_type_2.get(num_of_tasks);
            task_fileSize = ThreadLocalRandom.current().nextLong(10, 20 + 1);
            task_outputSize = ThreadLocalRandom.current().nextLong(10, 20 + 1);
//                            sum_tasks_lengths_2 = sum_tasks_lengths_2 + task_length;
            count_tasks_2 = count_tasks_2 + 1;
            length_tasks_2 = length_tasks_2 + task_length;
            num_of_long_IoT_tasks--;
            System.out.println("Toto su parametre ulohy IoT ulohy typu 2 " + num_of_tasks);
            System.out.println("Task Length = " + task_length);
            System.out.println("Deadline = " + task_deadline);
            System.out.println("Task FileSize = " + task_fileSize);
            System.out.println("Task OutputSize = " + task_outputSize);
//                            System.out.println("Pocet vyzadovanych jadier je = " + pesNumber);
            System.out.println(" ");
        } else if (num_of_long_IoT_tasks == 0) {
            task_length = lengths_for_IoT_type_1.get(num_of_tasks);
            task_deadline = deadlines_for_IoT_type_1.get(num_of_tasks);
            task_fileSize = ThreadLocalRandom.current().nextLong(10, 20 + 1);
            task_outputSize = ThreadLocalRandom.current().nextLong(10, 20 + 1);
//                            sum_tasks_lengths_1 = sum_tasks_lengths_1 + task_length;
            count_tasks_1 = count_tasks_1 + 1;
            length_tasks_1 = length_tasks_1 + task_length;
            num_of_short_IoT_tasks--;
            System.out.println("Toto su parametre ulohy IoT ulohy typu 1 " + num_of_tasks);
            System.out.println("Task Length = " + task_length);
            System.out.println("Deadline = " + task_deadline);
            System.out.println("Task FileSize = " + task_fileSize);
            System.out.println("Task OutputSize = " + task_outputSize);
//                            System.out.println("Pocet vyzadovanych jadier je = " + pesNumber);
            System.out.println(" ");
        }
    }


    private Cloudlet_IoT createCloudlet() {
        Cloudlet_IoT cloudlet = null;
        final var um = new UtilizationModelDynamic(0.2);
        num_of_tasks++;
        double task_deadline = 0.0;
//        System.out.println("ID of cloudlet: " + num_of_tasks + " length " + dataset_task_lengths.get(num_of_tasks));
//        System.out.println("Deadline of clodulet: " + task_deadline);


        Cloudlet cloudlet1 = new Cloudlet_IoT(100, CLOUDLET_PES)
                .setFileSize(1024)
                .setOutputSize(1024)
                .setUtilizationModelCpu(new UtilizationModelFull())
                .setUtilizationModelRam(um)
                .setUtilizationModelBw(um);
        cloudlet = (Cloudlet_IoT) cloudlet1;
        cloudlet.setDeadline(task_deadline);
        cloudlet.setCloudletID(num_of_tasks);
        return cloudlet;
    }


    /**
     * V simulácii sa neustále zisťuje, aký je aktuálny čas v sytéme, ak sa zistí,
     * že je aktuálny čas väčší alebo rovný času v ktorom má prísť nová množina úloh,
     * tak sa dynamicky vytvorí nová množina s úlohami a úlohy sa priradia na spracovanie,
     * rozvrhovacím algoritmom, ktorý je aktuálne nastavený
     *
     */
    private void createNewGroupOfCloudlets(final EventInfo evt) {
        final double currentTime = evt.getTime();
        int numOfWaitingTask = 0;
        int numOfSubmittedTask = 0;
        int numOfExecutingTask = 0;
        int numOfVms = 0;
        int mipsOfVms = 0;
        double idleVmListChange = -2.0;
        ArrayList<Double> loadForVmSetList = new ArrayList<>();
        List<Cloudlet_IoT> cloudletList2 = new ArrayList<>();
        List<Double> vmLastBussyTimeList = new ArrayList<>();
        List<Integer> idleVmsList = new ArrayList<>();
        List<Cloudlet_IoT> cloudletList3 = new ArrayList<>();
        num_of_short_IoT_tasks = (int) Math.floor(SettingOfSimulation.LOAD_SIZE * ((double) SettingOfSimulation.PART_OF_SHORT_IOT_TASKS / 100));
        num_of_long_IoT_tasks = (int) Math.ceil(SettingOfSimulation.LOAD_SIZE * ((double) SettingOfSimulation.PART_OF_LONG_IOT_TASKS / 100));


//        Uloženie časov do zoznamu vmLastBussyTime v ktorých boli virtuálne stroje posledne aktívne (spracovávali úlohu)
        for (int x = 0; x < vmList.size(); x++) {
            vmLastBussyTimeList.add(vmList.get(x).getLastBusyTime());
        }
        System.out.println(vmLastBussyTimeList);


//      zitenie maximálného a minimálneho času v ktorom bol niektorý z virtuálnych strojov aktívny
        double min_vm_bussy_time = Collections.min(vmLastBussyTimeList);
        double max_vm_bussy_time = Collections.max(vmLastBussyTimeList);

        previousMaxBussyTime = maxBussyTime;
        maxBussyTime = max_vm_bussy_time;

        System.out.println("Min je " + min_vm_bussy_time + " max je " + max_vm_bussy_time);


//          Zisťovanie, či sú aktuálne niektoré z virtuálnych strojov neaktívne,
//          ak sú niektoré virtuálne stroje neaktívne, tak si uložíme ich ID do zoznamu idleVmsList
        if(SettingOfSimulation.SCHEDULING_ALGORITHM == "Improved_EDF_algorithm") {

        if (min_vm_bussy_time != max_vm_bussy_time && previousMaxBussyTime != maxBussyTime) {

            for (int y = 0; y < vmLastBussyTimeList.size(); y++) {
                if (vmLastBussyTimeList.get(y) < max_vm_bussy_time) {
                    idleVmsList.add(y);
                }
            }
            System.out.println(idleVmsList);
            for (int i = 0; i < broker0.getCloudletSubmittedList().size(); i++) {

                Cloudlet_IoT waitingCloudlet = (Cloudlet_IoT) broker0.getCloudletSubmittedList().get(i);
                double startTime = waitingCloudlet.getStartTime();

                if (startTime == -1) {
                    cloudletList3.add(waitingCloudlet);
                }
            }
            // zisťovanie, či sú v systéme úlohy, ktoré čakajú na spracovanie, ak to platí, tak priraďujeme
            //  úlohy na spracovanie na neaktívne virtuálne stroje do kým sú všetky VMs aktívne
            while (idleVmsList.size() != 0 && cloudletList3.size() != 0) {

                Cloudlet_IoT selectedCloudlet = null;
                double earliestDeadline = Double.MAX_VALUE;
                for (int j = 0; j < cloudletList3.size(); j++) {

                    double task_deadline = cloudletList3.get(j).getDeadline();

                    // výpočet času, ktorý čakala úloha v systéme
                    double waiting_time = currentTime - cloudletList3.get(j).getArrivalTime();

                    // zníženie task deadline o čas, ktorý čakala úloha v systéme
                    task_deadline = task_deadline - waiting_time;


                    if (task_deadline < earliestDeadline) {
                        earliestDeadline = task_deadline;
                        selectedCloudlet = cloudletList3.get(j);
                    }

                }

                selectedCloudlet.setStatus(Cloudlet.Status.INSTANTIATED);
                selectedCloudlet.reset();
                broker0.getCloudletSubmittedList().remove(selectedCloudlet);
                System.out.println("CloudletList3 " + selectedCloudlet.getCloudletID());
                System.out.println("Idle VM s 0" + idleVmsList.get(0));
                broker0.submitCloudlet(selectedCloudlet);
                broker0.bindCloudletToVm(selectedCloudlet, vmList.get(idleVmsList.get(0)));
                cloudletList3.remove(selectedCloudlet);
                idleVmsList.remove(0);
                System.out.println("Toto je IDLE VM LIST " + idleVmsList);


                System.out.println("Uloha s ID " + selectedCloudlet.getCloudletID() + " a dlzkou " + selectedCloudlet.getLength() + " " + selectedCloudlet.getDeadline());
                System.out.println("Task deadline " + selectedCloudlet.getDeadline() + " new deadline " +
                        ((selectedCloudlet.getDeadline()) - (currentTime - selectedCloudlet.getArrivalTime())) + " arival time" + selectedCloudlet.getArrivalTime());
                System.out.println("");
            }

        }
    }

            for (int y = 0; y < vmList.size(); y++) {
                System.out.println("VM ID " + vmList.get(y).getId()  + " bussy time " + vmList.get(y).getLastBusyTime());
            }





//      overovanie, či je aktuálny čas vačší alebo rovný času v ktorom má prísť nová mnnožina úloh,
//      zároveň overujeme, či je potrebné ešte vytvárať nové množiny úloh
        if (currentTime >= arrivalTime && num_of_tasks < NUMBER_OF_CLOUDLETS-1) {

//            ...............................................................................
            int ACTUAL_LOAD = SettingOfSimulation.LOAD_SIZE;
            System.out.println("Vytvaram " + ACTUAL_LOAD + " novych uloh");
//            int ACTUAL_LOAD = ThreadLocalRandom.current().nextInt(INITIAL_CLOUDLETS_NUMBER,  LOAD_SIZE + 1);

                int count = 0;
                // vyváranie novej množiny úloh
                while (count < ACTUAL_LOAD) {

                    System.out.printf("%n# Creating 1 Cloudlet at time %.2f%n", evt.getTime());
                    final var cloudlet = createCloudlet();
                    cloudlet.setArrivalTime(currentTime);

                    // volanie funkcie ktorá načíta parametre všetkých úloh
                    getParametersOfTask();

                    cloudlet.setLength(task_length);
                    cloudlet.setDeadline(task_deadline);
                    cloudlet.setFileSize(task_fileSize);
                    cloudlet.setOutputSize(task_outputSize);
                    cloudletList2.add(cloudlet);
                    System.out.println("Cloudlet s deadlinom "+ cloudlet.getDeadline()+" a casom prichodu "+
                            cloudlet.getArrivalTime() + " a dlzkou " + cloudlet.getLength());
                    count++;
                }


            for (Vm vm : vmList){
                mipsOfVms = (int) (mipsOfVms + vm.getMips());
            }
            int numOfSuccessTask = 0;
            for (int i = 0; i < broker0.getCloudletSubmittedList().size(); i++) {
                Cloudlet_IoT cloudlet = (Cloudlet_IoT) broker0.getCloudletSubmittedList().get(i);
                if (cloudlet.getStatus() == Cloudlet.Status.SUCCESS) {
//                    System.out.println(i+" Cloudlet " + cloudlet.getCloudletID() + " bol uspesne spracovany");
                    numOfSuccessTask++;

                } else if (cloudlet.getStatus() == Cloudlet.Status.INEXEC) {
//                    System.out.println(i+" Cloudlet " + cloudlet.getCloudletID() + " sa spracovava");
                    numOfExecutingTask++;
                } else {
//                    System.out.println("Super Cloudlet s ID "+cloudlet.getCloudletID() +" je cakajuci" +" "+ cloudlet.getStatus());
                    numOfWaitingTask++;
                }

            }
            setNumOfCompletedTask(numOfSuccessTask);

            numOfSubmittedTask = broker0.getCloudletSubmittedList().size();
            numOfVms = broker0.getVmsNumber();
            System.out.println(numOfSubmittedTask + " uloh bolo odoslanych na " + numOfVms + " strojov" );
            System.out.println("Uspesne bolo dokoncenych celkovo " + numOfCompletedTask + " uloh");
            System.out.println("Uspesne dokoncenych predchadzajuca hodnota " + numOfcompletedTaskprevious);
            System.out.println("Aktualne sa spracuvava " + numOfExecutingTask + " uloh");
            System.out.println("Toto je pocet cakajuci uloh "+ numOfWaitingTask);
            System.out.println("Toto je pocet novych uloh "+ ACTUAL_LOAD);
            System.out.println("Toto je vykon vsetky strojov spolu "+ mipsOfVms + " MIPS");
            int numOfProcesedTask = (numOfCompletedTask - numOfcompletedTaskprevious) + numOfExecutingTask;
            int numOfRemainingTask = numOfWaitingTask + ACTUAL_LOAD;
            System.out.println("Vsetky skoncene " + numOfProcesedTask);
            System.out.println("Vsetky cakajuce " + numOfRemainingTask);

            runSchedulingAlgorithm((DatacenterBrokerSimple) broker0, cloudletList2, vmList, currentTime);
            arrivalTime = arrivalTime + SettingOfSimulation.ARRIVAL_TIME;
            System.out.println("Toto je pocet vyvorenych uloh " + cloudletList2.size());

            }
            System.out.println("Current time " + currentTime + " Arrival time " + arrivalTime);

    }

    private List<Vm> createVmsDynamicaly(int vmsToCreate, ArrayList<Double> vmTimelist) {
        final var newVmList = new ArrayList<Vm>(vmsToCreate);
        for (int i = 0; i < vmsToCreate; i++) {
            if (i % 4 == 0) {
                newVmList.add(createVm(VM_PES, 1000));
                this.loadOnVmList.add(vmTimelist.get(i%4));
            } else if (i % 4 == 1) {
                newVmList.add(createVm(VM_PES, 2000));
                this.loadOnVmList.add(vmTimelist.get(i%4));
            } else if (i % 4 == 2) {
                newVmList.add(createVm(VM_PES, 3000));
                this.loadOnVmList.add(vmTimelist.get(i%4));
            }
            else {
                newVmList.add(createVm(VM_PES, 4000));
                this.loadOnVmList.add(vmTimelist.get(i%4));
            }

        }

        this.vmList.addAll(newVmList);

        return newVmList;
    }

    void setNumOfCompletedTask(int current){
        numOfcompletedTaskprevious = numOfCompletedTask;
        numOfCompletedTask = current;
    }



//    zistenie počtu VM, ktore je potrebne vytvoriť
    int getNumOfNeededVm(int mipsToCreation){
        int currentMips = 0;
        int countOfVm = 0;
        int counter = 0;
        int vmMips [] = {1000, 2000, 3000, 4000};
        while(currentMips < mipsToCreation){
            if (counter == 4){
                counter = 0;
            }
            currentMips += vmMips[counter];
            countOfVm++;
            counter++;
        }

        System.out.println("Vytvorim stroje s vykonom " + currentMips);
        return countOfVm;
    }

    private void vmProcessingUpdateListener(VmHostEventInfo info) {
        final Vm vm = info.getVm();
        //Destroys VM 1 when its CPU usage reaches 90%
//        if(vm.getCpuPercentUtilization() < 0.8 && vm.isCreated()){
        if (vm.getIdleInterval() > 0.5 && vm.isCreated()) {
            System.out.println("Idle interval je " + vm.getIdleInterval());
            System.out.printf(
                    "%n# %.2f: Intentionally destroying %s due to CPU overload. Current VM CPU usage is %.2f%%%n",
                    info.getTime(), vm, vm.getCpuPercentUtilization() * 100);
            vm.shutdown();
//        }
        }

        datacenter0.getHostList().forEach(h -> System.out.printf("# %.2f: %s CPU Utilization %.2f%%%n", info.getTime(), h, h.getCpuPercentUtilization()*100));
    }



    //	Citanie datasetu z txt suboru
    public static ArrayList<Long> readDatasetFromFile(String type_of_dataset) throws FileNotFoundException {
        File file = new File(type_of_dataset);
        Scanner scanner = new Scanner(file);
        ArrayList<Long> longs = new ArrayList<>();
        while (scanner.hasNext()) {
            if (scanner.hasNextLong()) {
                longs.add(scanner.nextLong());
            } else {
                scanner.next();
            }
        }

        return longs;
    }

    //	Citanie deadlinov datasetu z txt suboru
    public static ArrayList<Double> readDeadlineFromFile(String type_of_dataset) throws FileNotFoundException {
        File file = new File(type_of_dataset);
        Scanner scanner = new Scanner(file);
        ArrayList<Double> doubles = new ArrayList<>();
        while (scanner.hasNext()) {
            if (scanner.hasNextLine()) {
                doubles.add(Double.valueOf(scanner.nextLine()));
            } else {
                scanner.next();
            }
        }
        return doubles;
    }

    public static void submitCloudletsFCFSAlgorithm(final DatacenterBrokerSimple broker0, List<Cloudlet_IoT> cloudletList, List<Vm> vmList, double currentTime) {
        List<Cloudlet_IoT> remainingCloudlets = new ArrayList<>(cloudletList);
        List<Cloudlet_IoT> scheduledCloudlets = new ArrayList<>();
        Map<Cloudlet_IoT, Vm> cloudletVmMap = new HashMap<>();

        while (!remainingCloudlets.isEmpty()) {
            Cloudlet_IoT selectedCloudlet = null;
            Vm selectedVm = null;

            for (int j = 0; j < remainingCloudlets.size(); j++) {
                for (int i = 0; i < vmList.size(); i++) {
                    selectedCloudlet = remainingCloudlets.get(j);
                    selectedVm = vmList.get(i);
                }
            }

            if (selectedCloudlet != null) {
                System.out.println("Uloha s ID " + selectedCloudlet.getCloudletID() +" a dlzkou " + selectedCloudlet.getLength()  );
                cloudletVmMap.put(selectedCloudlet, selectedVm);
                broker0.submitCloudlet(selectedCloudlet);
                scheduledCloudlets.add(selectedCloudlet);
                remainingCloudlets.remove(selectedCloudlet);
            }
        }

    }

    public static void submitCloudletsGreedyAlgorithm(final DatacenterBrokerSimple broker0, List<Cloudlet_IoT> cloudletList, List<Vm> vmList, double currentTime) {
        List<Cloudlet_IoT> remainingCloudlets = new ArrayList<>(cloudletList);
        List<Cloudlet_IoT> scheduledCloudlets = new ArrayList<>();

        while (!remainingCloudlets.isEmpty()) {
            Cloudlet_IoT selectedCloudlet = null;
            Vm selectedVm = null;
            long shortestLength = Long.MAX_VALUE;

            for (int j = 0; j < remainingCloudlets.size(); j++) {
                for (int i = 0; i < vmList.size(); i++) {
                    long task_length = remainingCloudlets.get(j).getLength();
                    if (task_length < shortestLength) {
                        shortestLength = task_length;
                        selectedCloudlet = remainingCloudlets.get(j);
                        selectedVm = vmList.get(i);
                    }
                }
            }

            if (selectedCloudlet != null) {
                System.out.println("Uloha s dlzkou " + selectedCloudlet.getLength() );
                broker0.submitCloudlet(selectedCloudlet);
                scheduledCloudlets.add(selectedCloudlet);
                remainingCloudlets.remove(selectedCloudlet);
            }
        }

    }


    public static void submitCloudletsEDFAlgorithm(final DatacenterBrokerSimple broker0, List<Cloudlet_IoT> cloudletList, List<Vm> vmList, double currentTime) {
        List<Cloudlet_IoT> remainingCloudlets = new ArrayList<>(cloudletList);
        List<Cloudlet_IoT> scheduledCloudlets = new ArrayList<>();


        while (!remainingCloudlets.isEmpty()) {
            Cloudlet_IoT selectedCloudlet = null;
            Vm selectedVm = null;
            double earliestDeadline = Double.MAX_VALUE;

            for (int j = 0; j < remainingCloudlets.size(); j++) {
                for (int i = 0; i < vmList.size(); i++) {
                        double task_deadline = remainingCloudlets.get(j).getDeadline();
                        if (task_deadline < earliestDeadline) {
                            earliestDeadline = task_deadline;
                            selectedCloudlet = remainingCloudlets.get(j);
                        }

                }
            }

            if (selectedCloudlet != null) {

                System.out.println("Uloha s ID " + selectedCloudlet.getCloudletID()+ " a dlzkou " + selectedCloudlet.getLength() + " " +selectedCloudlet.getDeadline());
                broker0.submitCloudlet(selectedCloudlet);
                scheduledCloudlets.add(selectedCloudlet);
                remainingCloudlets.remove(selectedCloudlet);
            }
        }
    }


    public static void submitCloudletsImprovedEDFAlgorithm(final DatacenterBrokerSimple broker0, List<Cloudlet_IoT> cloudletList, List<Vm> vmList, double currentTime) {
        List<Cloudlet_IoT> remainingCloudlets = new ArrayList<>(cloudletList);
        List<Cloudlet_IoT> scheduledCloudlets = new ArrayList<>();

//      prechádzanie zoznamu úloh, ktoré je potrebné priradiť na spracovanie
        while (!remainingCloudlets.isEmpty()) {
            Cloudlet_IoT selectedCloudlet = null;
            double earliestDeadline = Double.MAX_VALUE;

            for (int j = 0; j < remainingCloudlets.size(); j++) {

                    double task_deadline = remainingCloudlets.get(j).getDeadline();

//                  výpočet času, ktorý čakala úloha v systéme
                    double waiting_time = currentTime - remainingCloudlets.get(j).getArrivalTime();

//                  zníženie task deadline o čas, ktorý čakala úloha v systéme
                    task_deadline = task_deadline - waiting_time;


                    if (task_deadline < earliestDeadline) {
                        earliestDeadline = task_deadline;
                        selectedCloudlet = remainingCloudlets.get(j);
                    }
            }

            if (selectedCloudlet != null) {
                int vm_index = 0;
                int vm_max_idle_index = 0;
                double load_of_task_on_vm = 0.0;
                System.out.println("Uloha s ID " + selectedCloudlet.getCloudletID()+ " a dlzkou " + selectedCloudlet.getLength() + " " +selectedCloudlet.getDeadline());
                System.out.println("Task deadline " + selectedCloudlet.getDeadline() + " new deadline " +
                        ((selectedCloudlet.getDeadline()) - (currentTime - selectedCloudlet.getArrivalTime())));

                Boolean resultOFCondition = false;



//                if (condition1 == true){
//                    resultOFCondition = clasifyDataset1(selectedCloudlet);
//                } else if (condition2 == true){
//                    resultOFCondition = clasifyDataset2(selectedCloudlet);
//                } else {
//                    resultOFCondition = clasifyDataset3(selectedCloudlet);
//                }

                for (int x = 0; x < vmList.size(); x++) {
                    System.out.println(vmList.get(x).getIdleInterval());
                }


                //  klasifikácia vybratej úlohy podľa jej dĺžky a hodnoty LimitValue
                resultOFCondition = clasifyIoTTask(selectedCloudlet, limitValue);


                //  hľadanie virtuálne stroja s najnižšou záťažou z množiny virtuálnych strojov s výkonom 1000 a 2000 MIPS
                if (resultOFCondition){

                    double minimal_load_of_task_on_vm = Double.MAX_VALUE;
                    int indexOMinimalLoad = 0;
                    for (int i = 0; i < loadOnVmList.size(); i++) {
                        if (i % 4 == 0 || i % 4 == 1) {
                            double load_of_vm = loadOnVmList.get(i);
                            if (load_of_vm < minimal_load_of_task_on_vm) {
                                minimal_load_of_task_on_vm = load_of_vm;
                                indexOMinimalLoad = i;

                            }
                        }
                    }
                    vm_index = indexOMinimalLoad;
                    System.out.println("Vybral som " + vmList.get(vm_index).getMips() + " pre dlzku " + selectedCloudlet.getLength()
                            +" a deadline " + selectedCloudlet.getDeadline());

                    // hľadanie virtuálne stroja s najnižšou záťažou z množiny virtuálnych strojov s výkonom 3000 a 4000 MIPS
                }else {
                    double minimal_load_of_task_on_vm = Double.MAX_VALUE;
                    int indexOMinimalLoad = 0;
                    for (int i = 0; i < loadOnVmList.size(); i++) {
                        if (i % 4 == 2 || i % 4 == 3) {
                            double load_of_vm = loadOnVmList.get(i);
                            if (load_of_vm < minimal_load_of_task_on_vm) {
                                minimal_load_of_task_on_vm = load_of_vm;
                                indexOMinimalLoad = i;

                            }
                        }
                    }
                    vm_index = indexOMinimalLoad;
                }

                // výpočet záťaže danej úlohy na vybranom virtuálnom stroji
                load_of_task_on_vm = selectedCloudlet.getLength() / vmList.get(vm_index).getMips();

                System.out.println("Toto je posledny busy time VM "+vmList.get(vm_index).getId()+" "+ vmList.get(vm_index).getLastBusyTime());
                System.out.println("Toot je zataz "+ load_of_task_on_vm + " toto je cas cakania stroja " + vmList.get(vm_index).getIdleInterval());

                // aktualizácia záťaže vybraného virtuálneho stroja po priradení úlohy na spracovanie
                loadOnVmList.set(vm_index, loadOnVmList.get(vm_index) + load_of_task_on_vm);

                System.out.println("Vyberám mikrocloud " + vm_index + " s výkonom "+ vmList.get(vm_index).getMips()+ " MIPS");

                System.out.println("");

//              Uprava limit value podla zataze na strojoch
                //  hľadanie najnižšej záťaže z množiny virtuálnych strojov s výkonom 1000 a 2000 MIPS
                double mc_low_min_makespan = Double.MAX_VALUE;
                for (int i = 0; i < loadOnVmList.size(); i++) {
                    if (i % 4 == 0 || i % 4 == 1) {
                        double load_of_vm = loadOnVmList.get(i);
                        System.out.print(load_of_vm + " ");
                        if (load_of_vm < mc_low_min_makespan) {
                            mc_low_min_makespan = load_of_vm;
                        }
                    }
                }

                System.out.println("");
                //  hľadanie najnižšej záťaže z množiny virtuálnych strojov s výkonom 3000 a 4000 MIPS
                double mc_high_min_makespan = Double.MAX_VALUE;
                for (int i = 0; i < loadOnVmList.size(); i++) {
                    if (i % 4 == 2 || i % 4 == 3) {
                        double load_of_vm = loadOnVmList.get(i);
                        System.out.print(load_of_vm + " ");
                        if (load_of_vm < mc_high_min_makespan) {
                            mc_high_min_makespan = load_of_vm;
                        }
                    }
                }

//              uloženie predchadzajuceho rozdielu makespanov a vypocet aktualneho rozdielu makespanov
                setDiffOfMakespan(diffMakespan);
                diffMakespan = Math.abs(mc_low_min_makespan - mc_high_min_makespan);

                System.out.println("");
                System.out.println("Minimalny makespan MC_low je " + mc_low_min_makespan);
                System.out.println("Minimalny makespan MC_high je " + mc_high_min_makespan);
                System.out.println("DiffMakespanPrev je " + diffMakespanPrev);
                System.out.println("DiffMakespan je " + diffMakespan);
                System.out.println("LimitValue je " + limitValue);


                boolean LVChange = false;

                // zisťovanie, či je potrebné upraviť hodnotu LimitValue
                LVChange = setLVChange(load_of_task_on_vm);

                // upravenie hodnoty LimitValue podľa toho, ktorá z podmnožín virtuálnych strojov má väčšiu záťaž
                if (LVChange){
                    if (mc_low_min_makespan >= mc_high_min_makespan ){
                        limitValue = (int) (limitValue * 0.90); //0.65
                    } else {
                        limitValue = (int) (limitValue * 1.10); //1.35
                    }
                }



//                System.out.println(numOfTaskOnVmList);

                System.out.println(loadOnVmList);
                System.out.println("");
                broker0.submitCloudlet(selectedCloudlet);
                broker0.bindCloudletToVm(selectedCloudlet,vmList.get(vm_index));
                scheduledCloudlets.add(selectedCloudlet);
                remainingCloudlets.remove(selectedCloudlet);
            }
        }


    }

//  klasifikacia uloh podla dlzok pre tri rozne datasety
    public static boolean clasifyDataset1(Cloudlet_IoT cloudletIoT){
        boolean statement = false;
//        if (cloudletIoT.getDeadline() > 2.0){
        if (cloudletIoT.getLength() < 250){
            statement = true;
            return statement;
        }
        return statement;
    }

    public static boolean clasifyDataset2(Cloudlet_IoT cloudletIoT){
        boolean statement = false;
//        if (cloudletIoT.getDeadline() > 5.0){
        if (cloudletIoT.getLength() < 600){
            statement = true;
            return statement;
        }
        return statement;
    }
    public static boolean clasifyDataset3(Cloudlet_IoT cloudletIoT){
        boolean statement = false;
        if (cloudletIoT.getLength() < 500){
            statement = true;
            return statement;
        }
        return statement;
    }


//    klasifikacia uloh z lubovolneho datasetu pre algoritmus Improved EDF
public static boolean clasifyIoTTask(Cloudlet_IoT cloudletIoT, int limitValue){
    boolean statement = false;
    if (cloudletIoT.getLength() < limitValue){
        statement = true;
        return statement;
    }
    return statement;
}

// spustenie rozvrhovacieho algoritmu podla suboru SettingOfSimulation
    public static void runSchedulingAlgorithm(final DatacenterBrokerSimple broker0, List<Cloudlet_IoT> cloudletList, List<Vm> vmList, double currentTime){
        if (SettingOfSimulation.SCHEDULING_ALGORITHM == "EDF_algorithm"){
            submitCloudletsEDFAlgorithm(broker0, cloudletList, vmList, currentTime);
        } else if (SettingOfSimulation.SCHEDULING_ALGORITHM == "Improved_EDF_algorithm") {
            submitCloudletsImprovedEDFAlgorithm(broker0, cloudletList, vmList, currentTime);
        } else if (SettingOfSimulation.SCHEDULING_ALGORITHM == "FCFS_algorithm"){
            submitCloudletsFCFSAlgorithm(broker0, cloudletList, vmList, currentTime);
        } else if (SettingOfSimulation.SCHEDULING_ALGORITHM == "Greedy_algorithm") {
            submitCloudletsGreedyAlgorithm(broker0, cloudletList, vmList, currentTime);
        } else if (SettingOfSimulation.SCHEDULING_ALGORITHM == "Sapa_algorithm") {
            submitCloudletsOwnAlgorithm(broker0, cloudletList, vmList, currentTime);
        }
    }

    // dynamicky algoritmus mct (minimalny cas dokoncenia) s modelom taktov simulatora
    // kazdu ulohu priradime na vm, na ktorom sa dokonci najskor, davku uloh zoradime od najdlhsej
    // pole, v ktorom si pre kazdy vm evidujeme cas, kedy sa uvolni (dokonci vsetky doteraz priradene ulohy)
    // index v poli je cislo vm
    private static double[] nextFree;
    // predpokladam, ze cloudsim plus pracuje v taktoch, rovnako ako cloudsim
    // hodnota 0.109 s je priblizna, zistena pozorovanim vystupu simulacie
    private static final double TICK = 0.109;

    public static void submitCloudletsOwnAlgorithm(DatacenterBrokerSimple broker0, List<Cloudlet_IoT> cloudletList, List<Vm> vmList, double currentTime) {
        // ak by sa vsetky ulohy davky dokoncili skor, nez pride dalsia davka, nebudu ziadne udalosti
        // a simulacia by sa predcasne skoncila, preto ju drzime nazive do 150 s
        if (currentTime == 0.0) {
            broker0.getSimulation().terminateAt(150);
        }

        // pole vytvorime len raz, pri prvom volani metody
        // potrebujeme ho na to, aby sme pre kazdy vm vedeli, kedy sa uvolni
        if (nextFree == null) {
            nextFree = new double[vmList.size()];
        }

        // davku zoradime od najdlhsej ulohy po najkratsiu (napad z algoritmov max-min / lpt),
        // aby dlhe ulohy dostali najrychlejsie vm ako prve
        // zoradujeme kopiu zoznamu, povodny zoznam nechavame bez zmeny
        List<Cloudlet_IoT> sortedCloudlets = new ArrayList<>(cloudletList);
        sortedCloudlets.sort(Comparator.comparing(Cloudlet_IoT::getLength).reversed());

        // postupne prechadzame kazdu ulohu a vyberame, na ktory vm ju priradime
        // vyberame vm, na ktorom sa uloha dokonci najskor
        for (Cloudlet_IoT c : sortedCloudlets) {
            // najlepsi (najmensi) cas dokoncenia, ktory sme zatial nasli, a cislo vm, na ktorom sa dosiahol
            double bestFinish = Double.MAX_VALUE;
            int bestIndex = 0;

            for (int i = 0; i < vmList.size(); i++) {
                Vm vm = vmList.get(i);
                // [+] uloha moze zacat najskor v aktualnom case a najskor ked sa vm uvolni (podla toho, co nastane neskor)
                double start = Math.max(currentTime, nextFree[i]);
                // cas vykonavania ulohy zaokruhlime nahor na cely pocet taktov (predpokladam, ze cloudsim plus
                // pracuje rovnako v taktoch) a k tomu pridame este jeden takt
                double finish = start + (Math.ceil((c.getLength() / vm.getMips()) / TICK) + 1) * TICK;
                // ak je tento vm lepsi ako doterajsi najlepsi, zapamatame si ho
                if (finish < bestFinish) {
                    bestFinish = finish;
                    bestIndex = i;
                }
            }

            // priradime ulohu na vybrany vm
            broker0.submitCloudlet(c);
            broker0.bindCloudletToVm(c, vmList.get(bestIndex));
            // do pola zapiseme pre vybrany vm cas, kedy sa uvolni (cas dokoncenia tejto ulohy)
            nextFree[bestIndex] = bestFinish;
        }
    }


    public static void setDiffOfMakespan(double current){
        diffMakespanPrev = diffMakespan;
        diffMakespan = current;
    }


    // zisťovanie, či je potrebné upraviť hodnotu LimitValue
    public static boolean setLVChange(double makespanOfTask){
        boolean statement = false;
        if ((diffMakespan > diffMakespanPrev) && (diffMakespan > 2 * (makespanOfTask))){
            statement = true;
            return statement;
        } else {
            return statement;
        }

    }


    /**
     * Prints the Cloudlet objects
     *
     * @param list list of Cloudlets
     */
    private static void printCloudletList(List<Cloudlet> list){
        int size = list.size();


        Cloudlet_IoT cloudlet;
        Cloudlet cloudlet1;


        ArrayList<Integer>[] schedule_list = new ArrayList[loadOnVmList.size()];
//
//        ArrayList<Double>[] finish_time_list = new ArrayList[all_vm_count];
//
//
//        // inicializácia schedule listu
        for (int i = 0; i < loadOnVmList.size(); i++) {
            schedule_list[i] = new ArrayList<Integer>();
        }

//
//        // inicializacia finish time lsitu
//        for (int i = 0; i < all_vm_count; i++) {
//            finish_time_list[i] = new ArrayList<Double>();
//            finish_time_list[i].add(Double.valueOf(i));
//            finish_time_list[i].add(0.0);
//        }


        int all_cloudlet_count = size;
        System.out.println("Pocet uloh " + all_cloudlet_count);


        String indent = "    ";
        Log.printLine();
        Log.printLine("========== OUTPUT ==========");
        Log.printLine("Cloudlet ID" + indent + ""+ "STATUS" + indent + indent+
                "VM MIPS" + indent + "VM ID" + indent + indent + "Time" + indent + "Start Time" + indent + "Finish Time"+
                indent + "Order" +	indent + indent + "Deadline" + indent + indent + indent +"Processing Time"
                + indent  + "Arrival time" + indent  +"Length");

//        Collections.sort(list, Comparator.comparing(Cloudlet::getStartTime));

        DecimalFormat dft = new DecimalFormat("###.##");
        for (int i = 0; i < size; i++) {
            cloudlet1 = list.get(i);
            cloudlet = (Cloudlet_IoT) cloudlet1;
            String satisfaction = "";




            if (cloudlet.getStatus() == Cloudlet.Status.SUCCESS) {

                double proccesing_time = cloudlet.getFinishTime() - cloudlet.getArrivalTime();

                //Nacitanie deadlinov IoT uloh podla pouziteho datasetu
                task_deadline = cloudlet.getDeadline();
//                System.out.println("Toto je task deadline " + task_deadline);
//                task_deadline = cloudlet.getDeadline() + cloudlet.getArrivalTime();
//                System.out.println("Uloha s ID " + cloudlet.getCloudletID()+ " ma deadline  " + cloudlet.getDeadline() + "a dlzku " + cloudlet.getLength());

                //Rozhodovanie o tom ci bol deadline IoT uloh splneny
                if(task_deadline >= proccesing_time) {
//                if (cloudlet.getFinishTime() <= task_deadline) {
//                    System.out.println("Deadline je " + task_deadline + " Cas dokoncenia ulohy " + proccesing_time);
                    satisfaction = "SUCCESS";
                    successful_IoT_tasks++;
                } else {
//                    System.out.println("Uloha s ID "+ cloudlet.getCloudletID() +  " nesplnila deadline!!! " + task_deadline + " spracovanie ulohy trvalo " + proccesing_time);
                    failed_IoT_tasks++;
                    satisfaction = "FAILED";
                }

//                completed_tasks = completed_tasks + 1;

//				uloženie celkového času simulacie so zaokruhlenim na 2 desatinne miesta a pretypovanim na String
                if (i == size - 1) {
                    simulation_time = (Precision.round(cloudlet.getFinishTime(), 2));
                }

                Log.print(indent + cloudlet.getCloudletID() + indent + indent + "  ");
                Log.print(satisfaction);
                Log.printLine(indent + indent + cloudlet.getVm().getMips() + indent+ " "+ cloudlet.getVm().getId()+
                        indent + indent + indent + dft.format(cloudlet.getTotalExecutionTime()) +
                        indent  + " "+dft.format(cloudlet.getStartTime()) + indent + indent + indent + dft.format(cloudlet.getFinishTime())
                        + indent + indent + i +" " + indent + indent + cloudlet.getDeadline() + indent + indent
                        + dft.format(proccesing_time) + indent + indent + indent+
                        dft.format(cloudlet.getArrivalTime()) + indent + indent + indent + cloudlet.getLength() + indent + indent + cloudlet.getVm().getIdleInterval());


//				pridávanie id cloudletov do Arraylistu s virtuálnymi strojmi
//                int vm_id = (int) cloudlet.getVm().getId();
//                int cloudlet_id = cloudlet.getCloudletID();
//                schedule_list[vm_id].add(cloudlet_id);


//				naplnanie finish time listu casmi dokoncenia poslednych uloh na jednotlivych virtualnych strojoch
//                double taskFinishTime = cloudlet.getFinishTime();
//
//                if (taskFinishTime > finish_time_list[vm_id].get(1)){
//                    finish_time_list[vm_id].set(1, Precision.round(taskFinishTime, 2));
//                }

            }
        }




//		Zobrazenie cloudletov, ktoré boli spracované na virtuálnych strojoch
//        System.out.println(" ");
//        System.out.println("Tabuľka priradenia úloh na virtuálne stroje");
//        for (int i = 0; i < loadOnVmList.size(); i++) {
//            System.out.println("VM " + i);
//            for (int j = 0; j < schedule_list[i].size(); j++) {
//                System.out.print(schedule_list[i].get(j) + " ");
//            }
//            System.out.println();
//        }



        // Zobrazenie tabulky casov dokoncenia uloh na virtualnych strojoch
//        System.out.println(" ");
//        System.out.println("Tabuľka casov dokoncenia uloh na virtuálnych strojoch");
//        for (int i = 0; i < all_vm_count; i++) {
//            System.out.println("VM " + i);
//            for (int j = 0; j < finish_time_list[i].size(); j++) {
//                System.out.print(finish_time_list[i].get(j) + " ");
//            }
//            System.out.println();
//        }
//
//
////		vypocet kompletneho casu cakania vsetkych strojov na dokoncenie poslednej ulohy
//        System.out.println(" ");
//        for (int i = 0; i < all_vm_count; i++) {
//            double waiting_time = simulation_time - finish_time_list[i].get(1);
//            complete_waiting_time = complete_waiting_time + waiting_time;
//            complete_waiting_time = (Precision.round(complete_waiting_time, 2));
//            waiting_time = (Precision.round(waiting_time, 2));
//            System.out.println("Vm "+ i + " cakal  " + waiting_time +" sekund " );
//        }
//
//
//        avg_waiting_time = complete_waiting_time / all_vm_count;
//        avg_waiting_time = Precision.round(avg_waiting_time,2);
//        System.out.println(" ");
//        System.out.println("Kompletny cas cakania je: " + complete_waiting_time + " sekund ");
//        System.out.println("Priemerny cas cakania je: " + avg_waiting_time + " sekund");
//

//		zapis rovrhu do suboru
//		saveScheduleToFile(schedule_list);

    }

    public static String[] vytvorPoleStringov() {

        String[] poleRetazcov = new String[19];

        poleRetazcov[0] = SettingOfSimulation.PART_OF_SHORT_IOT_TASKS + "/" + SettingOfSimulation.PART_OF_LONG_IOT_TASKS;
        poleRetazcov[1] = String.valueOf(all_tasks_count);
        poleRetazcov[2] = SettingOfSimulation.SCHEDULING_ALGORITHM;
        poleRetazcov[3] = String.valueOf(percentage_of_successful_IoT_tasks);
        poleRetazcov[4] = String.valueOf(simulation_time);
        poleRetazcov[5] = String.valueOf(successful_IoT_tasks);
        poleRetazcov[6] = String.valueOf(count_tasks_1);
        poleRetazcov[7] = String.valueOf(count_tasks_2);
        poleRetazcov[8] = String.valueOf(sumTasksLengths);
        poleRetazcov[9] = String.valueOf(all_vm_mips);
        poleRetazcov[10] = String.valueOf(allVmCount);
        poleRetazcov[11] = String.valueOf(count_vm_0);
        poleRetazcov[12] = String.valueOf(count_vm_1);
        poleRetazcov[13] = String.valueOf(count_vm_2);
        poleRetazcov[14] = String.valueOf(count_vm_3);
        poleRetazcov[15] = String.valueOf(percentage_of_failed_tasks);
        poleRetazcov[16] = String.valueOf(SettingOfSimulation.NUM_OF_INITIAL_CLOUDLETS);
        poleRetazcov[17] = String.valueOf(SettingOfSimulation.LOAD_SIZE);
        poleRetazcov[18] = String.valueOf(SettingOfSimulation.ARRIVAL_TIME);

        return poleRetazcov;
    }

    public static void zapisDataDoCSVSuboru(String[] poleNaZapis) throws IOException {
        File subor = new File(SettingOfSimulation.NAME_OF_CSV_FILE);

        FileWriter fr = new FileWriter(subor, true);

        BufferedWriter br = new BufferedWriter(fr);

        br.newLine();

        for (int col = 0; col < poleNaZapis.length; col++) {
            br.write((poleNaZapis[col]) + ",");
        }

//		vyvtvorenie hlavicky csv suboru
//		br.write("short/long IoT tasks (%)"+","+"all_tasks_count"+","+"scheduling_algorithm"+","+"percentage_successful_tasks"+","+"makespan"+","
//				+"count_successful_tasks"+","+"count_short_tasks"+","+"count_long_tasks"+","+"all_tasks_lengths"+","+"all_vm_mips"+","+"all_vm_count"+","
//				+"count_vm_0"+","+"count_vm_1"+","+"count_vm_2"+","+"count_vm_3"+","+"percentage_of_failed_tasks"+","
//                + "count_initial_tasks"+","+"load_size"+","+ "arrival_time"+",");


        br.close();
    }

    //	vynulovanie statickych premennych
    public static void restore_static_variables(){
        arrivalTime = SettingOfSimulation.ARRIVAL_TIME;
        allVmCount = 0;
        INITIAL_CLOUDLETS_NUMBER = 50;
        NUMBER_OF_CLOUDLETS = SettingOfSimulation.NUM_OF_CLOUDLETS; //VM_PES_NUMBER;
        num_of_tasks = -1;
        ArrayList<Integer> dataset_task_lengths;
        ArrayList<Double> deadline_for_IoT_tasks;
        double task_deadline = 0.0;
        List<Cloudlet_IoT> assignedCloudletList = new ArrayList<>(INITIAL_CLOUDLETS_NUMBER);
        List<Cloudlet_IoT> remainingCloudletList = new ArrayList<>();
        List<Double> loadOnVmList = new ArrayList<>();
        List<Double> IdleIntervalOfVmList = new ArrayList<>();
        percentage_of_successful_IoT_tasks = 0.0;
        successful_IoT_tasks = 0;
        failed_IoT_tasks = 0;
        simulation_time = 0.0;
        numOfcompletedTaskprevious = 0;
        numOfCompletedTask = 0;
        sumTasksLengths = 0;
        List<Cloudlet_IoT> finished_cloudlet_list = new ArrayList<>();
        condition1 = false;
        condition2 = false;
        condition3 = false;

    }

}

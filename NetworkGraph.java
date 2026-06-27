import java.util.ArrayList;
import java.util.HashMap;

public class NetworkGraph {
    //store all devices  with names for fast lookup
    //Job: Fast device lookup by name
    HashMap<String,Device>devices=new HashMap<>();
    // Adjacency list — each device maps to its connected devices + edge weight
    HashMap<String, ArrayList<int[]>>adjList=new HashMap<>();
    // int[] = [deviceIndex, weight]
    // Keep ordered list of all devices
    ArrayList<Device>list=new ArrayList<>();
    void addDevice(Device device){
        devices.put(device.getName(),device);
        adjList.put(device.getName(),new ArrayList<>());
        list.add(device);

    }
    int getIndex(String name){
        for(int i=0;i<list.size();i++){
            if(list.get(i).getName().equals(name)){
            return i;
        }

    }
        return -1;
    }
    void addConnections(String to,String from,int weight){
        int fromIn=getIndex(from);
        int toIn=getIndex(to);
        adjList.get(from).add(new int[]{toIn, weight});
        adjList.get(to).add(new int[]{fromIn,weight});

    }
    Device getdevice(String name){
       return devices.get(name);
    }
    int getSize(){
        return list.size();
    }
}

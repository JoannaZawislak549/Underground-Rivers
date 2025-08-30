/*
Each river section connects two specific chambers.
The flow of weather is always one-way: from a higher-elevation chamber to a lower-elevation one.
Source chamber is a chamber that you can start in and eventually reach every single other chamber in the network.

Define Chamber class
Source is never pointed at
Highest elevation from connected chambers
Source is connected
1 —> 2
|    |
3—-> 4

 */


import java.util.*;

public class Chamber{
    int number;
    ArrayList<Chamber> connectedChambers = new ArrayList<>();
    int elevationLevel;

    public Chamber(int number, int elevationLevel){
        this.number = number;
        this.elevationLevel = elevationLevel;
    }

    public Chamber(int number, ArrayList<Chamber> connectedChambers, int elevationLevel){
        this.number = number;
        this.connectedChambers = connectedChambers;
        this.elevationLevel = elevationLevel;
    }

    public ArrayList<Chamber> getConnectedChambers() {
        return connectedChambers;
    }

    public int getElevationLevel() {
        return elevationLevel;
    }

    public int getNumber() {
        return number;
    }


    //I'm using Optional to handle null values.
    public static Optional<Chamber> findSource(ArrayList<Integer> elevations,
                                                 ArrayList<Chamber> chambers) {

        // Added check for empty list
        if (chambers.isEmpty()) {
            return Optional.empty();
        }
        int max = -1;
        //Changed my potential source to be the first chamber, not the number of chamber
        Chamber potentialSource = chambers.get(0);


        //I've changed the order of if statements, because there were a problem if
        // the first chamber was the highest one. Now it works fine for checking
        //if there is multiple potential sources.
        for (int i = 0; i < elevations.size(); i++) {

            if (elevations.get(i) == max) {
                return Optional.empty();
            }

            if (elevations.get(i) > max) {
                max = elevations.get(i);
                potentialSource = chambers.get(i);

            }
        }


        Queue<Chamber> queue = new LinkedList<>();
        queue.add(potentialSource);
        ArrayList<Boolean> visitedChamber = new ArrayList<>();

        //I filled the visitedChamber array with false values because I had
        // a problem in my queue checking loop (visitedChamber.get(cham.getNumber()) != true)
        for (int i = 0; i < chambers.size(); i++) {
            visitedChamber.add(false);
        }

        //Set true for my potential source
        visitedChamber.set(potentialSource.getNumber(), true);

        // if visitedChamber[i] -> i-th is visited

        // Fixed the queue checking loop, as you've suggested to think what
        // variable I'm using. I need to withdraw
        // number of chamber from the Chamber object and use it as an index.
        while (!queue.isEmpty()) {
            Chamber chamber = queue.poll();
            if (!chamber.getConnectedChambers().isEmpty()) {
                for (Chamber cham : chamber.getConnectedChambers()) {
                    if (visitedChamber.get(cham.getNumber()) != true) {
                        queue.add(cham);
                        visitedChamber.set(cham.getNumber(), true);
                    }
                }
            }
        }

        //Since I've filled visitedChamber array with false values, I can't compare
        // size with chamber list size. So I'm checking if there is any false value.
        //If there is false value I can't reach all chambers from potential source.
        if (!visitedChamber.contains(false)) {
            return Optional.of(potentialSource);
        }

        return Optional.empty();
    }

    public static void main(String[] args) {
        // Test case without a source chamber
        Chamber c0 = new Chamber(0, 10);
        Chamber c1 = new Chamber(1, 8);
        Chamber c2 = new Chamber(2, 6);
        Chamber c3 = new Chamber(3, 4);

        // Connections: c0 -> c2, c1 -> c3
        c0.getConnectedChambers().add(c2);
        c1.getConnectedChambers().add(c3);
        // No connection between c0 and c1 and no way to reach all chambers from a single source

        // List of all chambers
        ArrayList<Chamber> chambers = new ArrayList<>();
        chambers.add(c0);
        chambers.add(c1);
        chambers.add(c2);
        chambers.add(c3);

        // List of elevations
        ArrayList<Integer> elevations = new ArrayList<>();
        for (Chamber c : chambers) {
            elevations.add(c.getElevationLevel());
        }

        // Test method call
        Optional<Chamber> source = Chamber.findSource(elevations, chambers);
        if (source.isPresent()) {
            System.out.println("Source found, number of source chamber is " + source.get().getNumber());
        } else {
            System.out.println("No source chamber found.");
        }
    }
}

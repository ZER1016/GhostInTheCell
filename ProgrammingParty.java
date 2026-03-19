/*
Codingame Ghost in the Cell
https://www.codingame.com/ide/puzzle/ghost-in-the-cell

When sending, incorporate travel time ~~~
-> Check what is being sent where, and counter it (enemy bots) (For enemy/neutral bases)
-> Distance is funky
-> -> Entire map distance seems to be 20? Unsure

Target sends too much
Improve "Increment Production" code, we need better production

Target priority production. Find and attack most valuable target (production & distance) ~~~

If no enemies nearby AND no allies need help AND we have enough bots, attack anyway ~~~
-> If we have over X bots, attack enemies no matter what
*/

import java.util.*;
import java.io.*;
import java.math.*;

/**
 * Auto-generated code below aims at helping you parse
 * the standard input according to the problem statement.
 **/
class Player {

    static int minBots = 0;
    static int frameCounter = 0;

    public static void main(String args[]) {
        Scanner in = new Scanner(System.in);
        Random rand = new Random();
        Map<Integer,Map<Integer,Integer>> distancesMap = new HashMap<>();
        int factoryCount = in.nextInt(); // the number of factories
        int linkCount = in.nextInt(); // the number of links between factories
        
        for (int i = 0; i < linkCount; i++) {
            int factory1 = in.nextInt(); // Entity Id?
            int factory2 = in.nextInt(); // Entity Id?
            int distance = in.nextInt();

            if (!distancesMap.containsKey(factory1))
                distancesMap.put(factory1, new HashMap<Integer, Integer>());
            distancesMap.get(factory1).put(factory2, distance);

            if (!distancesMap.containsKey(factory2))
                distancesMap.put(factory2, new HashMap<Integer, Integer>());
            distancesMap.get(factory2).put(factory1, distance);
        }

        Set<Integer> enemyBombs = new HashSet<>();
        Set<Integer> ourBombs = new HashSet<>();
        int ourSentBombs = 0;
        int targetFactory = -1;

        //Makes sure we're sending somewhere
        boolean somewhereToSend = false;

        // game loop
        while (true) {
            ArrayList<Integer> ownedFactoryList = new ArrayList<Integer>();
            ArrayList<Integer> enemyFactoryList = new ArrayList<Integer>();
            ArrayList<Integer> enemyFactoryList1 = new ArrayList<Integer>();
            ArrayList<Integer> enemyFactoryList2 = new ArrayList<Integer>();
            ArrayList<Integer> enemyFactoryList3 = new ArrayList<Integer>();
            Set<Integer> realEnemyIDs = new HashSet<>();
            Map<Integer,Integer> factoryPopulationMap = new HashMap<>(); 
            Map<Integer, Integer> factoryProductionMap = new HashMap<>();
            int maxProduction = 0; // Maximum production of everything, maybe change to only enemy?

            int entityCount = in.nextInt(); // the number of entities (e.g. factories and troops)
            for (int i = 0; i < entityCount; i++) {
                int entityId = in.nextInt();
                String entityType = in.next();
                int arg1 = in.nextInt(); // Ownership
                int arg2 = in.nextInt(); // Number of cyborgs / Where cyborgs left from
                int arg3 = in.nextInt(); // Factory Production / Where the cyborgs are going
                int arg4 = in.nextInt(); // N/A / Number of cyborgs sent
                int arg5 = in.nextInt(); // N/A / Remaining number of turns until cyborgs arrive

                if (entityType.equalsIgnoreCase("factory"))
                {
                    if (arg3 > maxProduction)
                    {
                        maxProduction = arg3;
                    }

                    if (arg1 == 1)
                        ownedFactoryList.add(entityId);
                    else
                    {
                        if (arg1 == -1)
                            realEnemyIDs.add(entityId);
                        enemyFactoryList.add(entityId);
                        if (arg3 == 3)
                            enemyFactoryList3.add(entityId);
                        else if (arg3 == 2)
                            enemyFactoryList2.add(entityId);
                        else if (arg3 == 1)
                            enemyFactoryList1.add(entityId);
                    }

                    factoryPopulationMap.put(entityId,arg2);
                    factoryProductionMap.put(entityId,arg3);
                }
                if (entityType.equalsIgnoreCase("Bomb"))
                {
                    if (arg1 == 1)
                    {
                        ourBombs.add(entityId);
                        ourSentBombs = 1;
                    }
                    else
                        enemyBombs.add(entityId);
                }

            }

            // Write an action using System.out.println()
            // To debug: System.err.println("Debug messages...");

            ArrayList<Integer> possibleFactoryIDs = new ArrayList<>();
            ArrayList<Integer> nonPossibleFactoryIDs = new ArrayList<>();
            for (int id: ownedFactoryList)
            {
                int curPopulation = factoryPopulationMap.get(id);
                if (curPopulation > minBots)
                    possibleFactoryIDs.add(id);
                else
                    nonPossibleFactoryIDs.add(id);

            }

            ArrayList<String> outputAll = new ArrayList<>();
            for (int source : possibleFactoryIDs) // Increment Production
            {
                // Maybe check for if enemies have already sent their bombs? Add && enemyBombs.size() == 2?
                
                // Tier 0 production
                if (factoryPopulationMap.get(source) >= 10 && factoryProductionMap.get(source) == 0)
                {
                    outputAll.add("INC " + source);
                    factoryPopulationMap.put(source, factoryPopulationMap.get(source) - 10);
                }
                // Tier 1 production
                else if (frameCounter > 0 && ownedFactoryList.size() <= 4 && factoryPopulationMap.get(source) >= (minBots + 10))
                {
                    outputAll.add("INC " + source);
                    factoryPopulationMap.put(source, factoryPopulationMap.get(source) - 10);
                }
                // Tier 2 production
                else if (frameCounter > 0 && factoryPopulationMap.get(source) > (2*minBots+10) && factoryProductionMap.get(source) == 2)
                {
                    outputAll.add("INC " + source);
                    factoryPopulationMap.put(source, factoryPopulationMap.get(source) - 10);
                }
            }

            int maxEnemyFactory = -1;
            int maxEnemyPop = -1;
            int lastBombFrame = -100;
            for (int bombDestination : realEnemyIDs) // Sending Bombs
            {
                if (factoryProductionMap.get(bombDestination) == maxProduction)
                {
                    if (factoryPopulationMap.get(bombDestination) > maxEnemyPop)
                    {
                        maxEnemyFactory = bombDestination;
                        maxEnemyPop = factoryPopulationMap.get(bombDestination);
                    }
                }
            }

            int closestBombFactory = -1;
            int maxBots = 0;
            int sentBots = 0;
            int minBombDistance = Integer.MAX_VALUE;
            if (maxEnemyFactory != -1)
            {
                for (int bombSource : possibleFactoryIDs)
                {
                    
                    int distance = distancesMap.get(bombSource).get(maxEnemyFactory);
                    if (distance < minBombDistance)
                    {
                        closestBombFactory = bombSource;
                        minBombDistance = distance;
                    }
                }
                if (closestBombFactory != -1 && ourSentBombs == 0 && frameCounter - lastBombFrame > 10)
                {
                    outputAll.add("BOMB " + closestBombFactory + " " + maxEnemyFactory); // Send Bomb
                    targetFactory = maxEnemyFactory; // Set the factory to target
                    maxBots = factoryPopulationMap.get(targetFactory) - 10; // Get the factory's health
                    ourSentBombs = 1; // We've sent a bomb
                    
                    targetFactory = -1;
                }
            }

            for (int source : possibleFactoryIDs) // Sending Cyborgs
            {
                Set<Integer> sentPlaces = new HashSet<>();   
                int currentPopulation = factoryPopulationMap.get(source);

                boolean isProduction = false; // Checks production
                for (int enemy : enemyFactoryList)
                {
                    if (factoryProductionMap.get(enemy) != 0) // If there is an enemy with production
                        isProduction = true;
                }

                somewhereToSend = false;
                // Has to have bots to send, not have sent bots to this place, and ha production or is turn 0
                while (currentPopulation > minBots && sentPlaces.size() < enemyFactoryList.size() && (factoryProductionMap.get(source) != 0 || frameCounter == 0))
                {        
                    // If we've sent a bomb NOT at our own factory AND haven't send too many bots already
                    if (ourSentBombs > 0 && targetFactory != -1 && ownedFactoryList.indexOf(targetFactory) == -1 && sentBots < maxBots)
                    {
                        outputAll.add("MSG Targeting Factory " + targetFactory);
                        outputAll.add("MOVE " + source + " " + targetFactory + " " + 2);
                        currentPopulation -= 2;
                        sentBots += 2;

                        if (sentBots >= maxBots)
                            ourSentBombs = 0;
                    }

                    int minDistance = Integer.MAX_VALUE;
                    int currentMinID = -1;
                    int distance = Integer.MAX_VALUE;
                    // Check for each factory production value
                    for (int i = 0; i < enemyFactoryList.size(); i++)
                    {
                        int currentID = enemyFactoryList.get(i);
                        if (!sentPlaces.contains(currentID))
                        {
                            distance = distancesMap.get(source).get(currentID);                                
                            if (distance < minDistance)
                            {
                                // Make a map (?) of all possible targets with their distance and production values weighted together
                                // Then we'll send to targets with the best weight ~~~
                                minDistance = distance;
                                currentMinID = currentID;
                                somewhereToSend = true;
                            }
                        }
                    }

                    boolean sendingToAlly = false;
                    if ((distance > 12 || ((currentPopulation > 6*minBots || (factoryProductionMap.get(source) == 3)
                        && currentPopulation > 2*minBots))) && frameCounter > 20)
                    {
                        minDistance = Integer.MAX_VALUE;
                        
                        for (int i = 0; i < ownedFactoryList.size(); i++)
                        {
                            int currentID = ownedFactoryList.get(i);
                            if (!sentPlaces.contains(currentID) && currentID != source)
                            {
                                distance = distancesMap.get(source).get(currentID);
                                
                                if (distance < minDistance)
                                {
                                    minDistance = distance;
                                    if (factoryPopulationMap.get(currentID) <= (4-factoryProductionMap.get(currentID))*2*minBots)
                                    {
                                        // Add a min help value? See who needs help the most?
                                        sendingToAlly = true;
                                        currentMinID = currentID;
                                    }
                                }
                            }
                        }
                    }

                    // If we're sending somwhere and its a valid place
                    if (somewhereToSend && currentMinID != -1)
                    {
                        int destination = currentMinID; // Destination = most valueable target
                        sentPlaces.add(destination);

                        int destPop = factoryPopulationMap.get(destination); // Crashes when theres no destination
                        int amount = 0;

                        // If the targets production is 0 and can take, take
                        if (factoryProductionMap.get(destination) == 0 && factoryPopulationMap.get(source) - minBots >= destPop + 10)
                            amount = destPop + 10;

                        // If can take, take (counts production for neutral factories)
                        if (realEnemyIDs.contains(destination) && factoryPopulationMap.get(source) - minBots >= destPop + factoryProductionMap.get(destination))
                            //Take into account travel time? ~~~
                            amount = destPop + factoryProductionMap.get(destination);

                        // Else if it's neutral and can take, take
                        else if (factoryPopulationMap.get(source) - minBots >= destPop + 1)
                            amount = destPop + 1;

                        // Else if cant take, whittle down, try to take into account travel time ~~~
                        else if (factoryPopulationMap.get(source) > factoryProductionMap.get(destination) + 1)
                        {
                            // If its an enemy
                            if (realEnemyIDs.contains(destination))
                                amount = factoryProductionMap.get(destination) + 1;
                            // Else its neutral and has production
                            else if (factoryProductionMap.get(destination) != 0)
                                amount = factoryProductionMap.get(destination) + 1;
                        }
                        
                        // If we're sending to an ally, make sure we have enough bots OR they need it
                        if (sendingToAlly && currentMinID != -1 && ((factoryPopulationMap.get(source) > 6*minBots || (factoryProductionMap.get(source) == 3) &&
                        factoryPopulationMap.get(source) > 2*minBots) || factoryPopulationMap.get(destination) <= (4-factoryProductionMap.get(destination))*2*minBots))
                            outputAll.add("MOVE " + source + " " + destination + " " + amount);
                        // Else we're sending to an enemy and the enemy is producing, or theres no enemy production, or they're hiding bots there
                        else if (factoryProductionMap.get(destination) != 0 || !isProduction || factoryPopulationMap.get(destination) > 10)
                            outputAll.add("MOVE " + source + " " + destination + " " + amount);

                        currentPopulation -= amount;
                    }
                    // Else we're not sending somewhere ~~~
                    else
                        break;
                    
                }
            }

            outputAll.add("MSG Swashbuckling Space Pirates On The Very High Seas With Magic");
            outputAll.addLast("WAIT");
            String output = String.join(";", outputAll);

            System.out.println(output);
            
            minBots = 2; // Sets minbots to 2 after the first round, gets a bigger boost 

            int currentStorage = 0;
            for (int curFactory : ownedFactoryList)
                currentStorage += factoryPopulationMap.get(curFactory);
            if (currentStorage < 10 && ownedFactoryList.size() > 2)
                minBots = 5;

            frameCounter++; // Adds to the amount of frames
        }
    }
}


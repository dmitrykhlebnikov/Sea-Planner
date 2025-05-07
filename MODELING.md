## MODELING

## Use Case Diagram

![image](https://github.uio.no/IN2000-V25/team-40/assets/9731/e5804c84-4d2d-4628-b040-e35184589cd2)

## Activity Diagram
Main flow:
1. User clicks on "Velg værforhold" from the dropdown menu
2. User clicks on "Se bølgehøyde" to see waveheight
3. User chooses a threshold
4. The users threshold gets validated
5. The data is within the threshold
6. The waveheight is shown on the map as a heatmap



Alternative flow: \
3.1 User doesnt choose a spesific threshold \
3.2 The waveheight is shown on the map as a heatmap 

```mermaid
flowchart TD;
    Start((Start))
    Press([Click on Dropdown menu])
    Choose1([Choose weather condition])
    Choose2([Choose waveheight])
    Threshold{Choose a threshold}
    Validate([Threshold gets validert])
    Within{Data within threshold?}
    Display([Waveheight is shown on the map])
    Mark([Map gets marked])
    End((Stop))

    Start --> Press
    Press --> Choose1
    Choose1 --> Choose2
    Choose2 --> Threshold
    Threshold --Chosen threshold--> Validate
    Validate --> Within
    Within --Data within threshold--> Display
    Display --> End


   Threshold --Not chosen threshold--> Display
   Within --Data not within threshold--> Mark
   Mark --> Display
```


## Sequence Diagram
```mermaid
sequenceDiagram
  actor user as user
  participant HomeScreen/MapView as HomeScreen/MapView
  participant HomeScreenViewModel as HomeScreenViewModel
  participant GribRepository as GribRepository
  participant GribDataSourceRetrofit as GribDataSourceRetrofit

  user ->> HomeScreen/MapView: Choose waveheight
  HomeScreen/MapView ->> HomeScreenViewModel: getGribRepository()
  HomeScreenViewModel ->> GribRepository: getGribRepository()
  GribRepository ->> GribDataSourceRetrofit: pullGribFromApiRetrofit()
  alt Cant get data
    GribDataSourceRetrofit ->> HomeScreen/MapView: Returns None
    HomeScreen/MapView -->> user: Show error message
  else Fetched data
    GribDataSourceRetrofit -->> GribRepository: GribFile
    GribRepository -->> HomeScreenViewModel: GribRepository
    HomeScreenViewModel -->> HomeScreen/MapView: Repository
    HomeScreen/MapView ->> HomeScreen/MapView: Waves
    HomeScreen/MapView -->> user: Display waves as heatmap
  end
```

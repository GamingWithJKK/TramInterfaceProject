from openpyxl import load_workbook
import json
import time
from watchdog.observers import Observer
from watchdog.events import FileSystemEventHandler

def save_to_json(data, filename="route_data.json"):
    # save dictionary as JSON file
    with open(filename, "w") as f:
        json.dump(data, f, indent=4)
    print(f"Data saved in: {filename}")
class ExcelChangeHandler(FileSystemEventHandler):
    def __init__(self, callback):
        self.callback = callback

    def on_modified(self, event):
        if event.src_path.endswith(".xlsx"):  # Only monitors .xlsx files
            print(f"File change detected: {event.src_path}")
            self.callback()
def monitor_excel_changes(callback, path="."):
    event_handler = ExcelChangeHandler(callback)
    observer = Observer()
    observer.schedule(event_handler, path, recursive=True)
    observer.start()
    print(f"Started detecting changes: {path}")
    try:
        while True:
            time.sleep(1)
    except KeyboardInterrupt:
        observer.stop()
    observer.join()

def read_routes(routes, file):
    wb = load_workbook(file, data_only=True)
    index_sheet = wb['Index']
    # Reading Index sheet's LineNo and Description
    for row in index_sheet.iter_rows(min_row=2, values_only=True):
        stopping_code = row[0]
        description = row[1]
        if description:  # Check if description is not None or empty
            routes[stopping_code] = {
                'description': description,
                'departure': description.split(' to ')[0],
                'terminus': description.split(' to ')[1].split(' - ')[0],
                'stations': [],
                'travel_times': {},
                'ApproachStationVoiceMessage': {},
                'AtStationVoiceMessage': {}}
        else:
            flag = False
    # Read each line's stations in order
    for sheet in wb.sheetnames[2:]:  # First two pages are Cover and Index
        if '-' in sheet:  # Sheet names (which are also the lineNo), e.g '6-01'
            stopping_code = sheet
            route = routes.get(stopping_code)
            if not route:
                continue
            ws = wb[sheet]
            stations = []
            for row in ws.iter_rows(min_row=6, values_only=True):  # Following the structure - starting from 5th row
                station = row[0]
                if station and isinstance(station, str) and station != 'Stopping Code':
                    stations.append(station.strip())
            route['stations'] = stations
    wb.close()
    return routes

def calculate_travel_times(routes, distances_file):
    # Read distances in Distance file and calculate time
    wb = load_workbook(distances_file)
    distance_sheet = wb['Distance']
    distance_map = {}
    for row in distance_sheet.iter_rows(min_row=2, values_only=True):
        s1, s2, dist = row[0], row[1], row[2]
        distance_map[(s1, s2)] = dist
        distance_map[(s2, s1)] = dist  # Bi-direction***
    for route in routes.values():
        stations = route['stations']
        for i in range(len(stations) - 1):
            s1, s2 = stations[i], stations[i + 1]
            dist = distance_map.get((s1, s2), 0)
            time_sec = dist / 16.67  # assuming this is tram speed
            route['travel_times'][f"{s1}-{s2}"] = round(time_sec, 1)
    wb.close()
    return routes


def find_VoiceMessage(routes, file):
    # Load the workbook
    wb = load_workbook(file)

    # Iterate through all sheets (skip the first two sheets, which are 'Cover' and 'Index')
    for sheet in wb.sheetnames[2:]:
        if '-' in sheet:  # Assuming route worksheet names are formatted as '6-01'
            ws = wb[sheet]
            counter = 0
            routes[sheet]['ApproachStationVoiceMessage'][str(counter)] = 'MoveDownCar'
            routes[sheet]['AtStationVoiceMessage'][str(counter)] = ws['H'][5].value
            # Start from the 6th row
            for row in range(6, ws.max_row):
                counter += 1
                approach_value = ws['D'][row].value
                at_value = ws['H'][row].value
                # Check if both values are None, indicating the end of the data
                if approach_value is None and at_value is None:
                    break
                routes[sheet]['ApproachStationVoiceMessage'][str(counter)] = approach_value
                routes[sheet]['AtStationVoiceMessage'][str(counter)] = at_value
    wb.close()
    return routes

def main():
    def on_excel_change():
        routes = {}
        # File path
        armadale_file = 'PTA Armadale-Thornlie Line Route information_V3.0.1.5.xlsx'
        forrestfield_file = 'PTA Forrestfield-Airport Link Line Route information V3.0.1.7.xlsx'
        fremantle_file = 'PTA Fremantle Line Route information V3.0.1.5.xlsx'
        joondalup_file = 'PTA Joondalup-Butler Line Route information V3.0.1.6.xlsx'
        mandurah_file = 'PTA Mandurah Line Route information V3.0.1.7.xlsx'
        midland_file = 'PTA Midland Line Route information V3.0.1.7.xlsx'''
        distances_file = 'PTA Distances_V3.0.0.10.xlsx'
        messages_file = 'PTA Messages_V3.0.1.7.xlsx'
        # Processing files
        routes = read_routes(routes, armadale_file)
        routes = read_routes(routes, forrestfield_file)
        routes = read_routes(routes, fremantle_file)
        routes = read_routes(routes, joondalup_file)
        routes = read_routes(routes, mandurah_file)
        routes = read_routes(routes, midland_file)
        routes = calculate_travel_times(routes, distances_file)
        routes = find_VoiceMessage(routes, armadale_file)
        routes = find_VoiceMessage(routes, forrestfield_file)
        routes = find_VoiceMessage(routes, fremantle_file)
        routes = find_VoiceMessage(routes, joondalup_file)
        routes = find_VoiceMessage(routes, mandurah_file)
        routes = find_VoiceMessage(routes, midland_file)
        # Building dictionary for JSON
        output = {'routes': {}}
        for stopping_code, data in routes.items():
            output['routes'][stopping_code] = {
                'description': data['description'],
                'departure': data['departure'],
                'terminus': data['terminus'],
                'stations': data['stations'],
                'travel_times': data['travel_times'],
                'ApproachStationVoiceMessage': data['ApproachStationVoiceMessage'],
                'AtStationVoiceMessage': data['AtStationVoiceMessage']
            }

        save_to_json(output)
    monitor_excel_changes(on_excel_change)

if __name__ == '__main__':
    main()

HAAR CASCADE CLASSIFIER FOR VEHICLE DETECTION
==============================================

To enable vehicle detection, you need to download a Haar Cascade XML file for vehicle/car detection.

Option 1: Download from OpenCV GitHub
-------------------------------------
1. Visit: https://github.com/opencv/opencv/tree/master/data/haarcascades
2. Download: haarcascade_car.xml or haarcascade_cars.xml
3. Place it in this directory (src/main/resources/) as: haarcascade_car.xml

Option 2: Use OpenCV Installation
---------------------------------
If you have OpenCV installed locally:
1. Copy haarcascade_car.xml from OpenCV/data/haarcascades/
2. Place it in src/main/resources/

Note: The system will still run without this file, but vehicle detection will not work.
You can test the system with simulated vehicle counts.


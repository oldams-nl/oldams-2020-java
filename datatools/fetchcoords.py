import json
import requests
import mysql.connector
from mysql.connector import Error

def connect():
    """ Connect to MySQL database """
    try:
        conn = mysql.connector.connect(host='localhost',
                                       database='oldams',
                                       user='root',
                                       password='')
        if conn.is_connected():
            print('Connected to MySQL database')

        cursor = conn.cursor()

        cursor.execute("SELECT * FROM opendata_ready WHERE id != 1846")

        placeshash = {}

        rows = cursor.fetchall()
        for row in rows:
            place = row[11]

            pos = place.rfind('-')

            if (pos):
                place = place[:pos]

            if place in placeshash:
                print(place + " is already fetched")
                continue

            print("fetching " + place)

            placeshash[place] = 1

            url = 'https://maps.googleapis.com/maps/api/place/textsearch/json'

            params = dict(
                query=place,
                key='YOUR_GOOGLE_API_KEY',
            )

            resp = requests.get(url=url, params=params)

            insert_cursor = conn.cursor()

            data = resp.text

            insert_cursor.execute("""
            INSERT INTO places (address, data) VALUES(%(address)s, %(data)s)
            """, {
                'address': place,
                'data': data,
            })

            conn.commit()

            insert_cursor.close()

            #print(row[0])
            #subj_obj = json.loads(row[11])
            #subj = subj_obj[0]
            #print(subj)
            #print(row[0])

            #update_cursor = conn.cursor()

            # update_cursor.execute("""
            # UPDATE opendata_ready SET dc_subject = %(SUBJECT)s WHERE id = %(ID)s
            # """, {
            #     'SUBJECT': subj,
            #     'ID': row[0]
            # })
            #
            # conn.commit()
            #
            # update_cursor.close()
            # print(row[0])
            # print(subj)

            #update_cursor.commit()
        print(len(placeshash))
    except Error as e:
        print(e)

    finally:
        conn.close()

if __name__ == '__main__':
    connect()
